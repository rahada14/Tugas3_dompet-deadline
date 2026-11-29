package com.dompetdeadline.view;

import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.TugasRepository;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TugasPanel extends JPanel {
    private final TugasRepository repo = new TugasRepository();
    private final Runnable onDataChanged;
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private final JTextField txtJudul = new JTextField(15);
    private final JTextField txtMatkul = new JTextField(15);
    private final JTextField txtTenggat = new JTextField(15);
    private final JComboBox<String> cbPrioritas = new JComboBox<>(new String[]{"TINGGI", "SEDANG", "RENDAH"});
    private final JCheckBox chkSelesai = new JCheckBox("Tandai Sudah Selesai");
    private final JButton btnSimpan = UITheme.createButton("Simpan Tugas", UITheme.PRIMARY);

    // Komponen Bonus: Pencarian & Filter Tugas
    private final JTextField txtCari = new JTextField(15);
    private final JComboBox<String> cbFilterPrioritas = new JComboBox<>(new String[]{"Semua Prioritas", "TINGGI", "SEDANG", "RENDAH"});
    private final JComboBox<String> cbFilterStatus = new JComboBox<>(new String[]{"Semua Status", "Aktif", "Selesai"});

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Judul", "Mata Kuliah", "Tenggat", "Prioritas", "Status", "Total Biaya"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
    private List<Tugas> currentList;
    private Integer selectedId = null;

    public TugasPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(UITheme.createCardBorder("Form Tugas Kuliah"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtTenggat.setText(LocalDateTime.now().plusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(buatLabel("Judul Tugas:"), gbc);
        gbc.gridx = 1; formPanel.add(txtJudul, gbc);
        gbc.gridx = 2; formPanel.add(buatLabel("Mata Kuliah:"), gbc);
        gbc.gridx = 3; formPanel.add(txtMatkul, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(buatLabel("Tenggat (yyyy-MM-dd HH:mm):"), gbc);
        gbc.gridx = 1; formPanel.add(txtTenggat, gbc);
        gbc.gridx = 2; formPanel.add(buatLabel("Prioritas:"), gbc);
        gbc.gridx = 3; formPanel.add(cbPrioritas, gbc);

        gbc.gridx = 1; gbc.gridy = 2; formPanel.add(chkSelesai, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        JButton btnToggle = UITheme.createButton("Ubah Status Selesai", UITheme.SUCCESS);
        JButton btnHapus = UITheme.createButton("Hapus", UITheme.DANGER);
        JButton btnReset = UITheme.createButton("Batal / Baru", UITheme.NEUTRAL_BTN);

        btnSimpan.addActionListener(e -> simpanTugas());
        btnToggle.addActionListener(e -> toggleStatus());
        btnHapus.addActionListener(e -> hapusTugas());
        btnReset.addActionListener(e -> resetForm());

        btnPanel.add(btnSimpan);
        btnPanel.add(btnToggle);
        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Panel Tabel + Search & Filter Bar
        JPanel tableContainer = new JPanel(new BorderLayout(8, 8));
        tableContainer.setBorder(UITheme.createCardBorder("Daftar Tugas Kuliah & Akumulasi Biaya"));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        txtCari.putClientProperty("JTextField.placeholderText", "Cari judul atau mata kuliah...");
        filterBar.add(new JLabel("Cari:"));
        filterBar.add(txtCari);
        filterBar.add(new JLabel("Prioritas:"));
        filterBar.add(cbFilterPrioritas);
        filterBar.add(new JLabel("Status:"));
        filterBar.add(cbFilterStatus);

        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { terapkanFilter(); }
        });
        cbFilterPrioritas.addActionListener(e -> terapkanFilter());
        cbFilterStatus.addActionListener(e -> terapkanFilter());

        UITheme.styleTable(table);
        table.setRowSorter(sorter);
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                lbl.setFont(UITheme.FONT_BOLD);
                lbl.setForeground("Selesai".equals(String.valueOf(val)) ? UITheme.SUCCESS : UITheme.WARNING);
                return lbl;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                Tugas t = currentList.get(table.convertRowIndexToModel(table.getSelectedRow()));
                selectedId = t.getId();
                txtJudul.setText(t.getJudul());
                txtMatkul.setText(t.getMataKuliah());
                txtTenggat.setText(t.getTenggatFormatted());
                cbPrioritas.setSelectedItem(t.getPrioritas());
                chkSelesai.setSelected(t.isSelesai());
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
            filters.add(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(keyword), 1, 2));
        }
        String prio = (String) cbFilterPrioritas.getSelectedItem();
        if (prio != null && !"Semua Prioritas".equals(prio)) {
            filters.add(RowFilter.regexFilter("^" + prio + "$", 4));
        }
        String status = (String) cbFilterStatus.getSelectedItem();
        if (status != null && !"Semua Status".equals(status)) {
            filters.add(RowFilter.regexFilter("^" + status + "$", 5));
        }
        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private JLabel buatLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BOLD);
        return lbl;
    }

    public JButton getDefaultButton() { return btnSimpan; }

    public void setTugasList(List<Tugas> list) {
        this.currentList = list;
        tableModel.setRowCount(0);
        for (Tugas t : list) {
            tableModel.addRow(new Object[]{
                    t.getId(), t.getJudul(), t.getMataKuliah(), t.getTenggatFormatted(),
                    t.getPrioritas(), t.isSelesai() ? "Selesai" : "Aktif", rupiah.format(t.getTotalBiaya())
            });
        }
    }

    private void simpanTugas() {
        String judul = txtJudul.getText().trim();
        String matkul = txtMatkul.getText().trim();
        String tenggatStr = txtTenggat.getText().trim();

        if (judul.isEmpty() || matkul.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul dan Mata Kuliah wajib diisi.", "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LocalDateTime tenggat;
        try {
            tenggat = LocalDateTime.parse(tenggatStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tenggat salah. Gunakan yyyy-MM-dd HH:mm.",
                    "Validasi Tanggal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Tugas t = new Tugas(selectedId == null ? 0 : selectedId, judul, matkul, tenggat,
                    (String) cbPrioritas.getSelectedItem(), chkSelesai.isSelected());
            if (selectedId == null) repo.insert(t);
            else repo.update(t);

            resetForm();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Data tugas berhasil disimpan.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan tugas: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleStatus() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih tugas pada tabel terlebih dahulu.");
            return;
        }
        Tugas t = currentList.get(table.convertRowIndexToModel(row));
        try {
            repo.toggleSelesai(t.getId(), !t.isSelesai());
            onDataChanged.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah status: " + ex.getMessage());
        }
    }

    private void hapusTugas() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih tugas yang akan dihapus terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus tugas ini? Transaksi terkait tetap aman.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                repo.delete(selectedId);
                resetForm();
                onDataChanged.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus tugas: " + ex.getMessage());
            }
        }
    }

    private void resetForm() {
        selectedId = null;
        txtJudul.setText("");
        txtMatkul.setText("");
        txtTenggat.setText(LocalDateTime.now().plusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        cbPrioritas.setSelectedIndex(0);
        chkSelesai.setSelected(false);
        table.clearSelection();
    }
}
