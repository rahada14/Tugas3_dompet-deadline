package com.dompetdeadline.view;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransaksiPanel extends JPanel {
    private final TransaksiRepository transaksiRepo = new TransaksiRepository();
    private final KategoriRepository kategoriRepo = new KategoriRepository();
    private final Runnable onDataChanged;
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private final JTextField txtTanggal = new JTextField(12);
    private final JTextField txtJumlah = new JTextField(12);
    private final JComboBox<Kategori> cbKategori = new JComboBox<>();
    private final JComboBox<TugasItem> cbTugas = new JComboBox<>();
    private final JTextField txtCatatan = new JTextField(20);
    private final JButton btnSimpan = UITheme.createButton("Simpan Transaksi", UITheme.PRIMARY);

    // Komponen Bonus: Pencarian & Filter
    private final JTextField txtCari = new JTextField(16);
    private final JComboBox<String> cbFilterJenis = new JComboBox<>(new String[]{"Semua Jenis", "PEMASUKAN", "PENGELUARAN"});

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Tanggal", "Kategori", "Jenis", "Jumlah", "Tugas Terkait", "Catatan"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
    private List<Transaksi> currentList;
    private Integer selectedId = null;

    private static class TugasItem {
        final Tugas tugas;
        TugasItem(Tugas tugas) { this.tugas = tugas; }
        @Override public String toString() {
            return tugas == null ? "-- Tidak Terkait Tugas --" : tugas.toString();
        }
    }

    public TransaksiPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(UITheme.createCardBorder("Catat Transaksi Keuangan"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtTanggal.setText(LocalDate.now().toString());

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(buatLabel("Tanggal (yyyy-MM-dd):"), gbc);
        gbc.gridx = 1; formPanel.add(txtTanggal, gbc);
        gbc.gridx = 2; formPanel.add(buatLabel("Jumlah (Rp):"), gbc);
        gbc.gridx = 3; formPanel.add(txtJumlah, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(buatLabel("Kategori:"), gbc);
        gbc.gridx = 1; formPanel.add(cbKategori, gbc);

        JPanel katBtnBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        JButton btnTambahKategori = UITheme.createButton("+ Kategori", UITheme.SUCCESS);
        JButton btnAturAnggaran = UITheme.createButton("Atur Anggaran", UITheme.WARNING);
        btnTambahKategori.addActionListener(e -> dialogTambahKategori());
        btnAturAnggaran.addActionListener(e -> dialogAturAnggaran());
        katBtnBox.add(btnTambahKategori);
        katBtnBox.add(btnAturAnggaran);
        gbc.gridx = 2; gbc.gridwidth = 2; formPanel.add(katBtnBox, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(buatLabel("Tugas Terkait (Opsional):"), gbc);
        gbc.gridx = 1; formPanel.add(cbTugas, gbc);
        gbc.gridx = 2; formPanel.add(buatLabel("Catatan:"), gbc);
        gbc.gridx = 3; formPanel.add(txtCatatan, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        JButton btnHapus = UITheme.createButton("Hapus", UITheme.DANGER);
        JButton btnReset = UITheme.createButton("Batal / Baru", UITheme.NEUTRAL_BTN);

        btnSimpan.addActionListener(e -> simpanTransaksi());
        btnHapus.addActionListener(e -> hapusTransaksi());
        btnReset.addActionListener(e -> resetForm());

        btnPanel.add(btnSimpan);
        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Panel Tabel + Search & Filter Bar
        JPanel tableContainer = new JPanel(new BorderLayout(8, 8));
        tableContainer.setBorder(UITheme.createCardBorder("Daftar Riwayat Transaksi"));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        txtCari.putClientProperty("JTextField.placeholderText", "Cari kategori, tugas, atau catatan...");
        filterBar.add(new JLabel("Cari:"));
        filterBar.add(txtCari);
        filterBar.add(new JLabel("Filter Jenis:"));
        filterBar.add(cbFilterJenis);

        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { terapkanFilter(); }
        });
        cbFilterJenis.addActionListener(e -> terapkanFilter());

        UITheme.styleTable(table);
        table.setRowSorter(sorter);
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                lbl.setFont(UITheme.FONT_BOLD);
                lbl.setForeground("PEMASUKAN".equals(String.valueOf(val)) ? UITheme.SUCCESS : UITheme.DANGER);
                return lbl;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                Transaksi tr = currentList.get(table.convertRowIndexToModel(table.getSelectedRow()));
                selectedId = tr.getId();
                txtTanggal.setText(tr.getTanggal().toString());
                txtJumlah.setText(String.valueOf(tr.getJumlah()));
                txtCatatan.setText(tr.getCatatan() != null ? tr.getCatatan() : "");
                pilihKategoriById(tr.getKategoriId());
                pilihTugasById(tr.getTugasId());
            }
        });

        tableContainer.add(filterBar, BorderLayout.NORTH);
        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableContainer, BorderLayout.CENTER);
    }

    private void terapkanFilter() {
        List<RowFilter<Object, Object>> filters = new ArrayList<>();
        String keyword = txtCari.getText().trim();
        if (!keyword.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(keyword), 2, 5, 6));
        }
        String jenisDipilih = (String) cbFilterJenis.getSelectedItem();
        if (jenisDipilih != null && !"Semua Jenis".equals(jenisDipilih)) {
            filters.add(RowFilter.regexFilter("^" + jenisDipilih + "$", 3));
        }
        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private JLabel buatLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BOLD);
        return lbl;
    }

    public JButton getDefaultButton() { return btnSimpan; }

    public void updateData(List<Transaksi> transaksiList, List<Kategori> kategoriList, List<Tugas> tugasList) {
        this.currentList = transaksiList;
        tableModel.setRowCount(0);
        for (Transaksi t : transaksiList) {
            tableModel.addRow(new Object[]{
                    t.getId(), t.getTanggal(), t.getNamaKategori(), t.getJenisKategori(),
                    rupiah.format(t.getJumlah()), t.getJudulTugas() != null ? t.getJudulTugas() : "-", t.getCatatan()
            });
        }
        cbKategori.removeAllItems();
        for (Kategori k : kategoriList) cbKategori.addItem(k);

        cbTugas.removeAllItems();
        cbTugas.addItem(new TugasItem(null));
        for (Tugas tg : tugasList) cbTugas.addItem(new TugasItem(tg));
    }

    private void dialogTambahKategori() {
        JTextField txtNama = new JTextField();
        JComboBox<String> cbJenis = new JComboBox<>(new String[]{"PENGELUARAN", "PEMASUKAN"});
        JTextField txtAnggaran = new JTextField("0");
        Object[] fields = {
            "Nama Kategori:", txtNama,
            "Jenis:", cbJenis,
            "Batas Anggaran Bulanan Rp (0 = tanpa batas):", txtAnggaran
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Tambah Kategori Baru", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String nama = txtNama.getText().trim();
            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama kategori tidak boleh kosong.");
                return;
            }
            try {
                long anggaran = Long.parseLong(txtAnggaran.getText().trim());
                kategoriRepo.insert(new Kategori(0, nama, (String) cbJenis.getSelectedItem(), Math.max(0, anggaran)));
                onDataChanged.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Input tidak valid: " + ex.getMessage());
            }
        }
    }

    private void dialogAturAnggaran() {
        Kategori kat = (Kategori) cbKategori.getSelectedItem();
        if (kat == null || !"PENGELUARAN".equalsIgnoreCase(kat.getJenis())) {
            JOptionPane.showMessageDialog(this, "Pilih kategori berjenis PENGELUARAN terlebih dahulu.");
            return;
        }
        String input = JOptionPane.showInputDialog(this,
                "Masukkan batas anggaran bulanan untuk '" + kat.getNama() + "' (Rp):",
                kat.getAnggaranBulanan());
        if (input != null) {
            try {
                long nilai = Long.parseLong(input.trim());
                if (nilai < 0) throw new NumberFormatException();
                kategoriRepo.updateAnggaran(kat.getId(), nilai);
                onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Anggaran bulanan berhasil diperbarui.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Masukkan angka bulat >= 0.");
            }
        }
    }

    private void simpanTransaksi() {
        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(txtTanggal.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus yyyy-MM-dd (contoh: 2026-11-26).",
                    "Validasi Tanggal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        long jumlah;
        try {
            jumlah = Long.parseLong(txtJumlah.getText().trim());
            if (jumlah <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka bulat positif dalam Rupiah.",
                    "Validasi Jumlah", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Kategori kat = (Kategori) cbKategori.getSelectedItem();
        if (kat == null) {
            JOptionPane.showMessageDialog(this, "Pilih kategori terlebih dahulu.");
            return;
        }

        TugasItem tugasItem = (TugasItem) cbTugas.getSelectedItem();
        Integer tugasId = (tugasItem != null && tugasItem.tugas != null) ? tugasItem.tugas.getId() : null;

        try {
            Transaksi tr = new Transaksi();
            if (selectedId != null) tr.setId(selectedId);
            tr.setTanggal(tanggal);
            tr.setJumlah(jumlah);
            tr.setKategoriId(kat.getId());
            tr.setTugasId(tugasId);
            tr.setCatatan(txtCatatan.getText().trim());

            if (selectedId == null) transaksiRepo.insert(tr);
            else transaksiRepo.update(tr);

            resetForm();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan transaksi: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusTransaksi() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang akan dihapus terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus transaksi ini?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                transaksiRepo.delete(selectedId);
                resetForm();
                onDataChanged.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus transaksi: " + ex.getMessage());
            }
        }
    }

    private void pilihKategoriById(int id) {
        for (int i = 0; i < cbKategori.getItemCount(); i++) {
            if (cbKategori.getItemAt(i).getId() == id) { cbKategori.setSelectedIndex(i); break; }
        }
    }

    private void pilihTugasById(Integer id) {
        if (id == null) { cbTugas.setSelectedIndex(0); return; }
        for (int i = 1; i < cbTugas.getItemCount(); i++) {
            if (cbTugas.getItemAt(i).tugas.getId() == id) { cbTugas.setSelectedIndex(i); break; }
        }
    }

    private void resetForm() {
        selectedId = null;
        txtTanggal.setText(LocalDate.now().toString());
        txtJumlah.setText("");
        txtCatatan.setText("");
        if (cbTugas.getItemCount() > 0) cbTugas.setSelectedIndex(0);
        table.clearSelection();
    }
}
