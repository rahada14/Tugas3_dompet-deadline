package com.dompetdeadline.service;

import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.TugasRepository;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ReminderService {
    private final TugasRepository tugasRepo = new TugasRepository();
    private final TugasService tugasService = new TugasService();
    private final Set<Integer> sudahDinotifikasi = new HashSet<>();
    private TrayIcon trayIcon;
    private Timer timer;

    public ReminderService() {
        setupSystemTray();
    }

    private void setupSystemTray() {
        if (SystemTray.isSupported()) {
            try {
                SystemTray tray = SystemTray.getSystemTray();
                Image image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2 = (Graphics2D) image.getGraphics();
                g2.setColor(new Color(41, 128, 185));
                g2.fillOval(0, 0, 16, 16);
                g2.dispose();

                trayIcon = new TrayIcon(image, "Dompet Deadline");
                trayIcon.setImageAutoSize(true);
                tray.add(trayIcon);
            } catch (Exception ignored) {
                trayIcon = null;
            }
        }
    }

    public void start() {
        cekTenggat(); // Cek langsung saat aplikasi dibuka
        timer = new Timer(60_000, e -> cekTenggat()); // Cek tiap 1 menit
        timer.start();
    }

    public void cekTenggat() {
        try {
            List<Tugas> semuaTugas = tugasRepo.findAllWithTotalBiaya();
            List<Tugas> mendesak = tugasService.cariTugasMendesak24Jam(semuaTugas, LocalDateTime.now());
            for (Tugas t : mendesak) {
                if (!sudahDinotifikasi.contains(t.getId())) {
                    sudahDinotifikasi.add(t.getId());
                    kirimNotifikasi(t);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void kirimNotifikasi(Tugas t) {
        String judul = "Pengingat Tenggat (< 24 Jam)";
        String pesan = String.format("Tugas '%s' (%s) jatuh tempo pada %s!",
                t.getJudul(), t.getMataKuliah(), t.getTenggatFormatted());

        if (trayIcon != null) {
            trayIcon.displayMessage(judul, pesan, TrayIcon.MessageType.WARNING);
        } else {
            SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(null, pesan, judul, JOptionPane.WARNING_MESSAGE)
            );
        }
    }
}
