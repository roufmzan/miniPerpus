package com.kelaspvd.miniperpus.dao;

import com.kelaspvd.miniperpus.database.DatabaseConnection;
import com.kelaspvd.miniperpus.model.Lokasi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pengelolaan data master lokasi singgah (Tugas 15 No. 1).
 */
public class LokasiDAO {

    public List<Lokasi> cari(String keyword) throws SQLException {
        List<Lokasi> daftar = new ArrayList<>();
        boolean adaCari = keyword != null && !keyword.isBlank();
        String sql = adaCari
                ? "SELECT id_lokasi, nama_lokasi, desa, kecamatan, COALESCE(kontak, '-') AS kontak "
                + "FROM lokasi WHERE nama_lokasi LIKE ? OR desa LIKE ? OR kecamatan LIKE ? OR kontak LIKE ? "
                + "ORDER BY nama_lokasi"
                : "SELECT id_lokasi, nama_lokasi, desa, kecamatan, COALESCE(kontak, '-') AS kontak "
                + "FROM lokasi ORDER BY nama_lokasi";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (adaCari) {
                String pola = "%" + keyword.trim() + "%";
                ps.setString(1, pola);
                ps.setString(2, pola);
                ps.setString(3, pola);
                ps.setString(4, pola);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new Lokasi(
                            rs.getInt("id_lokasi"),
                            rs.getString("nama_lokasi"),
                            rs.getString("desa"),
                            rs.getString("kecamatan"),
                            rs.getString("kontak")
                    ));
                }
            }
        }
        return daftar;
    }

    public boolean namaSudahAda(String namaLokasi, Integer excludeId) throws SQLException {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM lokasi WHERE nama_lokasi = ?"
                : "SELECT COUNT(*) FROM lokasi WHERE nama_lokasi = ? AND id_lokasi <> ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaLokasi);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void tambah(String namaLokasi, String desa, String kecamatan, String kontak) throws SQLException {
        String sql = "INSERT INTO lokasi (nama_lokasi, desa, kecamatan, kontak) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaLokasi);
            ps.setString(2, desa);
            ps.setString(3, kecamatan);
            ps.setString(4, kontak);
            ps.executeUpdate();
        }
    }

    public void ubah(int idLokasi, String namaLokasi, String desa, String kecamatan, String kontak)
            throws SQLException {
        String sql = "UPDATE lokasi SET nama_lokasi = ?, desa = ?, kecamatan = ?, kontak = ? WHERE id_lokasi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaLokasi);
            ps.setString(2, desa);
            ps.setString(3, kecamatan);
            ps.setString(4, kontak);
            ps.setInt(5, idLokasi);
            ps.executeUpdate();
        }
    }

    public boolean hapus(int idLokasi) throws SQLException {
        String sqlCek = "SELECT COUNT(*) FROM kunjungan WHERE id_lokasi = ?";
        String sqlHapus = "DELETE FROM lokasi WHERE id_lokasi = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement psCek = conn.prepareStatement(sqlCek)) {
                psCek.setInt(1, idLokasi);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return false;
                    }
                }
            }
            try (PreparedStatement psHapus = conn.prepareStatement(sqlHapus)) {
                psHapus.setInt(1, idLokasi);
                return psHapus.executeUpdate() > 0;
            }
        }
    }
}
