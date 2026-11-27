package com.dompetdeadline.repository;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_FOLDER = System.getProperty("user.home") + File.separator + ".dompetdeadline";
    private static final String DB_URL = "jdbc:sqlite:" + DB_FOLDER + File.separator + "dompet_deadline.db";

    static {
        File folder = new File(DB_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        initTables();
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    private static void initTables() {
        String sqlKategori = "CREATE TABLE IF NOT EXISTS kategori (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nama TEXT NOT NULL," +
                "jenis TEXT NOT NULL CHECK(jenis IN ('PEMASUKAN', 'PENGELUARAN'))," +
                "anggaran_bulanan INTEGER NOT NULL DEFAULT 0" +
                ");";

        String sqlTugas = "CREATE TABLE IF NOT EXISTS tugas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "judul TEXT NOT NULL," +
                "mata_kuliah TEXT NOT NULL," +
                "tenggat TEXT NOT NULL," +
                "prioritas TEXT NOT NULL CHECK(prioritas IN ('TINGGI', 'SEDANG', 'RENDAH'))," +
                "selesai INTEGER NOT NULL DEFAULT 0" +
                ");";

        String sqlTransaksi = "CREATE TABLE IF NOT EXISTS transaksi (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "tanggal TEXT NOT NULL," +
                "jumlah INTEGER NOT NULL," +
                "kategori_id INTEGER NOT NULL," +
                "tugas_id INTEGER," +
                "catatan TEXT," +
                "FOREIGN KEY(kategori_id) REFERENCES kategori(id) ON DELETE RESTRICT," +
                "FOREIGN KEY(tugas_id) REFERENCES tugas(id) ON DELETE SET NULL" +
                ");";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlKategori);
            stmt.execute(sqlTugas);
            stmt.execute(sqlTransaksi);

            // Migrasi otomatis jika database lama belum punya kolom anggaran_bulanan
            try {
                stmt.execute("ALTER TABLE kategori ADD COLUMN anggaran_bulanan INTEGER NOT NULL DEFAULT 0;");
            } catch (SQLException ignored) {}

            var rs = stmt.executeQuery("SELECT COUNT(*) FROM kategori");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO kategori (nama, jenis, anggaran_bulanan) VALUES ('Uang Saku', 'PEMASUKAN', 0)");
                stmt.execute("INSERT INTO kategori (nama, jenis, anggaran_bulanan) VALUES ('Beasiswa / Gaji', 'PEMASUKAN', 0)");
                stmt.execute("INSERT INTO kategori (nama, jenis, anggaran_bulanan) VALUES ('Makan & Minum', 'PENGELUARAN', 750000)");
                stmt.execute("INSERT INTO kategori (nama, jenis, anggaran_bulanan) VALUES ('Print & Alat Tulis', 'PENGELUARAN', 150000)");
                stmt.execute("INSERT INTO kategori (nama, jenis, anggaran_bulanan) VALUES ('Kuota & Internet', 'PENGELUARAN', 100000)");
                stmt.execute("INSERT INTO kategori (nama, jenis, anggaran_bulanan) VALUES ('Transportasi', 'PENGELUARAN', 200000)");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
