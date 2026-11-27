package com.dompetdeadline.repository;

import com.dompetdeadline.model.Kategori;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KategoriRepository {
    public List<Kategori> findAll() throws SQLException {
        List<Kategori> list = new ArrayList<>();
        String sql = "SELECT id, nama, jenis, anggaran_bulanan FROM kategori ORDER BY jenis, nama";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Kategori(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("jenis"),
                        rs.getLong("anggaran_bulanan")
                ));
            }
        }
        return list;
    }

    public int insert(Kategori k) throws SQLException {
        String sql = "INSERT INTO kategori (nama, jenis, anggaran_bulanan) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, k.getNama());
            ps.setString(2, k.getJenis());
            ps.setLong(3, k.getAnggaranBulanan());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public void updateAnggaran(int kategoriId, long anggaranBaru) throws SQLException {
        String sql = "UPDATE kategori SET anggaran_bulanan = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, anggaranBaru);
            ps.setInt(2, kategoriId);
            ps.executeUpdate();
        }
    }
}
