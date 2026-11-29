package com.dompetdeadline.view;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.service.KeuanganService;
import com.dompetdeadline.service.TugasService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;

public class DashboardPanel extends JPanel {
    private final KeuanganService keuanganService = new KeuanganService();
    private final TugasService tugasService = new TugasService();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private final JComboBox<YearMonth> cbBulan = new JComboBox<>();
    private final JLabel lblSisaUang = new JLabel("Rp 0");
    private final JLabel lblBiayaTugasAktif = new JLabel("Rp 0");
    private final JLabel lblAlertAnggaran = new JLabel("");
    private final JPanel alertBox = new JPanel(new BorderLayout());

    private final DefaultTableModel modelTenggat = new DefaultTableModel(
            new String[]{"Judul Tugas", "Mata Kuliah", "Tenggat", "Prioritas"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final GrafikPanel grafikPanel = new GrafikPanel();

    private List<Transaksi> cacheTransaksi;
    private List<Tugas> cacheTugas;
    private List<Kategori> cacheKategori;

    public DashboardPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel topBar = new JPanel(new BorderLayout());
        JLabel lblHeading = new JLabel("Ringkasan Keuangan & Tenggat");
        lblHeading.setFont(UITheme.FONT_TITLE);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JLabel lblPeriode = new JLabel("Periode Bulan:");
        lblPeriode.setFont(UITheme.FONT_BOLD);

        YearMonth now = YearMonth.now();
        for (int i = -6; i <= 2; i++) cbBulan.addItem(now.plusMonths(i));
        cbBulan.setSelectedItem(now);
        cbBulan.addActionListener(e -> renderStatistik());

        filterPanel.add(lblPeriode);
        filterPanel.add(cbBulan);
        topBar.add(lblHeading, BorderLayout.WEST);
        topBar.add(filterPanel, BorderLayout.EAST);

        // Banner Peringatan Anggaran
        alertBox.setBackground(new Color(254, 242, 242));
        alertBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.DANGER, 1),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)
        ));
        lblAlertAnggaran.setForeground(new Color(185, 28, 28));
        lblAlertAnggaran.setFont(UITheme.FONT_BOLD);
        alertBox.add(lblAlertAnggaran, BorderLayout.CENTER);
        alertBox.setVisible(false);

        JPanel northWrapper = new JPanel(new BorderLayout(6, 6));
        northWrapper.add(topBar, BorderLayout.NORTH);
        northWrapper.add(alertBox, BorderLayout.SOUTH);
        add(northWrapper, BorderLayout.NORTH);

        // Panel Konten Utama (Kartu KPI + Tabel Tenggat + Grafik Batang)
        JPanel mainBody = new JPanel();
        mainBody.setLayout(new BoxLayout(mainBody, BoxLayout.Y_AXIS));

        JPanel cardsPanel = new JPanel(new GridLayout(1, 2, 14, 0));
        cardsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));
        cardsPanel.add(buatKartuKPI("Sisa Uang Bulan Berjalan", "Pemasukan dikurangi pengeluaran", lblSisaUang, UITheme.SUCCESS));
        cardsPanel.add(buatKartuKPI("Total Biaya Tugas Aktif", "Akumulasi pengeluaran tugas belum selesai", lblBiayaTugasAktif, UITheme.WARNING));

        JTable tblTenggat = new JTable(modelTenggat);
        UITheme.styleTable(tblTenggat);
        tblTenggat.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                lbl.setFont(UITheme.FONT_BOLD);
                String p = String.valueOf(val);
                if ("TINGGI".equals(p)) lbl.setForeground(UITheme.DANGER);
                else if ("SEDANG".equals(p)) lbl.setForeground(UITheme.WARNING);
                else lbl.setForeground(UITheme.SUCCESS);
                return lbl;
            }
        });

        JScrollPane scrollTenggat = new JScrollPane(tblTenggat);
        scrollTenggat.setBorder(UITheme.createCardBorder("3 Tenggat Terdekat (Belum Selesai)"));
        scrollTenggat.setPreferredSize(new Dimension(500, 140));
        scrollTenggat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));

        grafikPanel.setPreferredSize(new Dimension(500, 270));
        grafikPanel.setMinimumSize(new Dimension(400, 240));

        mainBody.add(cardsPanel);
        mainBody.add(Box.createVerticalStrut(10));
        mainBody.add(scrollTenggat);
        mainBody.add(Box.createVerticalStrut(10));
        mainBody.add(grafikPanel);

        JScrollPane bodyScroll = new JScrollPane(mainBody);
        bodyScroll.setBorder(null);
        bodyScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(bodyScroll, BorderLayout.CENTER);
    }

    private JPanel buatKartuKPI(String judul, String subjudul, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(4, 2));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 5, 1, 1, accentColor),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JLabel title = new JLabel(judul);
        title.setFont(UITheme.FONT_BOLD);

        JLabel subtitle = new JLabel(subjudul);
        subtitle.setFont(UITheme.FONT_BODY.deriveFont(11.5f));

        valueLabel.setFont(UITheme.FONT_KPI);
        valueLabel.setForeground(accentColor);

        JPanel textTop = new JPanel(new GridLayout(2, 1));
        textTop.setOpaque(false);
        textTop.add(title);
        textTop.add(subtitle);

        card.add(textTop, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void updateData(List<Transaksi> transaksiList, List<Tugas> tugasList, List<Kategori> kategoriList) {
        this.cacheTransaksi = transaksiList;
        this.cacheTugas = tugasList;
        this.cacheKategori = kategoriList;
        renderStatistik();
    }

    private void renderStatistik() {
        if (cacheTransaksi == null || cacheTugas == null) return;
        YearMonth bulanDipilih = (YearMonth) cbBulan.getSelectedItem();

        long sisa = keuanganService.hitungSisaUangBulan(cacheTransaksi, bulanDipilih);
        lblSisaUang.setText(rupiah.format(sisa));
        lblSisaUang.setForeground(sisa < 0 ? UITheme.DANGER : UITheme.SUCCESS);

        long biayaAktif = tugasService.hitungTotalBiayaTugasAktif(cacheTugas);
        lblBiayaTugasAktif.setText(rupiah.format(biayaAktif));

        modelTenggat.setRowCount(0);
        for (Tugas t : tugasService.ambilTigaTenggatTerdekat(cacheTugas)) {
            modelTenggat.addRow(new Object[]{
                    t.getJudul(), t.getMataKuliah(), t.getTenggatFormatted(), t.getPrioritas()
            });
        }

        if (cacheKategori != null) {
            List<String> alerts = keuanganService.cekPeringatanAnggaran(cacheTransaksi, cacheKategori, bulanDipilih);
            if (!alerts.isEmpty()) {
                lblAlertAnggaran.setText("Peringatan Anggaran: " + String.join("  |  ", alerts));
                alertBox.setVisible(true);
            } else {
                alertBox.setVisible(false);
            }
        }

        grafikPanel.setData(keuanganService.hitungPengeluaranPerKategori(cacheTransaksi, bulanDipilih));
    }
}
