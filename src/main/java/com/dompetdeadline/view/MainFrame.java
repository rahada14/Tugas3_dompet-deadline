package com.dompetdeadline.view;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;
import com.dompetdeadline.repository.TugasRepository;
import com.dompetdeadline.service.CsvExportService;
import com.dompetdeadline.service.CsvImportService;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;

public class MainFrame extends JFrame {
    private final TransaksiRepository transaksiRepo = new TransaksiRepository();
    private final TugasRepository tugasRepo = new TugasRepository();
    private final KategoriRepository kategoriRepo = new KategoriRepository();
    private final CsvExportService csvExportService = new CsvExportService();
    private final CsvImportService csvImportService = new CsvImportService();

    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final TransaksiPanel transaksiPanel;
    private final TugasPanel tugasPanel;
    private List<Transaksi> latestTransaksi;

    public MainFrame() {
        setTitle("Dompet Deadline — Keuangan & Tenggat Mahasiswa");
        setSize(980, 720);
        setMinimumSize(new Dimension(840, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        transaksiPanel = new TransaksiPanel(this::refreshAllData);
        tugasPanel = new TugasPanel(this::refreshAllData);

        setupMenuBar();

        // Header Banner Gradasi Royal Maroon
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(96, 14, 39),
                        getWidth(), getHeight(), new Color(159, 18, 57)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        banner.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        JLabel appTitle = new JLabel("Dompet Deadline");
        appTitle.setFont(UITheme.FONT_TITLE.deriveFont(22f));
        appTitle.setForeground(Color.WHITE);

        JLabel appTagline = new JLabel("Pantau saldo bulanan, batas anggaran & biaya riil setiap tugas kuliah");
        appTagline.setFont(UITheme.FONT_BODY);
        appTagline.setForeground(new Color(255, 228, 230));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setOpaque(false);
        titleBox.add(appTitle);
        titleBox.add(appTagline);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);

        JButton btnTema = UITheme.createButton(UITheme.isDarkMode() ? "Mode Terang" : "Mode Gelap", new Color(76, 5, 25));
        btnTema.addActionListener(e -> {
            boolean nextDark = !UITheme.isDarkMode();
            UITheme.applyTheme(nextDark);
            SwingUtilities.updateComponentTreeUI(this);
            btnTema.setText(nextDark ? "Mode Terang" : "Mode Gelap");
            refreshAllData();
        });

        JButton btnQuickImport = UITheme.createButton("Impor CSV", new Color(180, 83, 9));
        btnQuickImport.addActionListener(e -> imporCsv());

        JButton btnQuickExport = UITheme.createButton("Ekspor CSV", new Color(21, 128, 61));
        btnQuickExport.addActionListener(e -> eksporCsv());

        rightActions.add(btnTema);
        rightActions.add(btnQuickImport);
        rightActions.add(btnQuickExport);

        banner.add(titleBox, BorderLayout.WEST);
        banner.add(rightActions, BorderLayout.EAST);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_BOLD);
        tabbedPane.addTab("  Dashboard  ", dashboardPanel);
        tabbedPane.addTab("  Transaksi Keuangan  ", transaksiPanel);
        tabbedPane.addTab("  Tugas Kuliah  ", tugasPanel);

        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx == 1) getRootPane().setDefaultButton(transaksiPanel.getDefaultButton());
            else if (idx == 2) getRootPane().setDefaultButton(tugasPanel.getDefaultButton());
            else getRootPane().setDefaultButton(null);
        });

        add(banner, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        refreshAllData();
    }

    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menuBerkas = new JMenu("Berkas");
        menuBerkas.setFont(UITheme.FONT_BODY);

        JMenuItem itemImporCsv = new JMenuItem("Impor Transaksi dari CSV...");
        JMenuItem itemEksporCsv = new JMenuItem("Ekspor Transaksi ke CSV...");
        JMenuItem itemKeluar = new JMenuItem("Keluar");

        itemImporCsv.setFont(UITheme.FONT_BODY);
        itemEksporCsv.setFont(UITheme.FONT_BODY);
        itemKeluar.setFont(UITheme.FONT_BODY);

        itemImporCsv.addActionListener(e -> imporCsv());
        itemEksporCsv.addActionListener(e -> eksporCsv());
        itemKeluar.addActionListener(e -> System.exit(0));

        menuBerkas.add(itemImporCsv);
        menuBerkas.add(itemEksporCsv);
        menuBerkas.addSeparator();
        menuBerkas.add(itemKeluar);
        menuBar.add(menuBerkas);
        setJMenuBar(menuBar);
    }

    public void refreshAllData() {
        new SwingWorker<DataBundle, Void>() {
            @Override
            protected DataBundle doInBackground() throws Exception {
                DataBundle bundle = new DataBundle();
                bundle.transaksi = transaksiRepo.findAll();
                bundle.tugas = tugasRepo.findAllWithTotalBiaya();
                bundle.kategori = kategoriRepo.findAll();
                return bundle;
            }

            @Override
            protected void done() {
                try {
                    DataBundle bundle = get();
                    latestTransaksi = bundle.transaksi;
                    dashboardPanel.updateData(bundle.transaksi, bundle.tugas, bundle.kategori);
                    transaksiPanel.updateData(bundle.transaksi, bundle.kategori, bundle.tugas);
                    tugasPanel.setTugasList(bundle.tugas);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Gagal memuat data: " + ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void imporCsv() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                int jumlah = csvImportService.importTransaksi(file);
                refreshAllData();
                JOptionPane.showMessageDialog(this, "Berhasil mengimpor " + jumlah + " transaksi dari CSV.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengimpor CSV: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void eksporCsv() {
        if (latestTransaksi == null || latestTransaksi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada data transaksi untuk diekspor.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("transaksi_dompet_deadline.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            try {
                csvExportService.exportTransaksi(latestTransaksi, file);
                JOptionPane.showMessageDialog(this, "Data berhasil diekspor ke:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengekspor CSV: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static class DataBundle {
        List<Transaksi> transaksi;
        List<Tugas> tugas;
        List<Kategori> kategori;
    }
}
