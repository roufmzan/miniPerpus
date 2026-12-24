package com.kelaspvd.miniperpus.dao;

import com.kelaspvd.miniperpus.database.DatabaseConnection;
import com.kelaspvd.miniperpus.model.Buku;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pengelolaan data master buku.
 */
public class BukuDAO {

    public List<Buku> cari(String keyword) throws SQLException {
        List<Buku> daftar = new ArrayList<>();
        boolean adaCari = keyword != null && !keyword.isBlank();
        String sql = adaCari
                ? "SELECT id_buku, kode_buku, judul, pengarang, tahun_terbit, stok FROM buku "
                + "WHERE kode_buku LIKE ? OR judul LIKE ? OR pengarang LIKE ? ORDER BY judul"
                : "SELECT id_buku, kode_buku, judul, pengarang, tahun_terbit, stok FROM buku ORDER BY judul";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (adaCari) {
                String pola = "%" + keyword.trim() + "%";
                ps.setString(1, pola);
                ps.setString(2, pola);
                ps.setString(3, pola);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new Buku(
                            rs.getInt("id_buku"),
                            rs.getString("kode_buku"),
                            rs.getString("judul"),
                            rs.getString("pengarang"),
                            rs.getInt("tahun_terbit"),
                            rs.getInt("stok")
                    ));
                }
            }
        }
        return daftar;
    }

    public boolean kodeSudahAda(String kodeBuku, Integer excludeId) throws SQLException {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM buku WHERE kode_buku = ?"
                : "SELECT COUNT(*) FROM buku WHERE kode_buku = ? AND id_buku <> ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeBuku);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void tambah(String kodeBuku, String judul, String pengarang, int tahunTerbit, int stok)
            throws SQLException {
        String sql = "INSERT INTO buku (kode_buku, judul, pengarang, tahun_terbit, stok) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeBuku);
            ps.setString(2, judul);
            ps.setString(3, pengarang);
            ps.setInt(4, tahunTerbit);
            ps.setInt(5, stok);
            ps.executeUpdate();
        }
    }

    public void ubah(int idBuku, String kodeBuku, String judul, String pengarang, int tahunTerbit, int stok)
            throws SQLException {
        String sql = "UPDATE buku SET kode_buku = ?, judul = ?, pengarang = ?, tahun_terbit = ?, stok = ? "
                + "WHERE id_buku = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeBuku);
            ps.setString(2, judul);
            ps.setString(3, pengarang);
            ps.setInt(4, tahunTerbit);
            ps.setInt(5, stok);
            ps.setInt(6, idBuku);
            ps.executeUpdate();
        }
    }

    public boolean hapus(int idBuku) throws SQLException {
        String sqlCek = "SELECT COUNT(*) FROM peminjaman WHERE id_buku = ? AND status = 'DIPINJAM'";
        String sqlHapus = "DELETE FROM buku WHERE id_buku = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement psCek = conn.prepareStatement(sqlCek)) {
                psCek.setInt(1, idBuku);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return false;
                    }
                }
            }
            try (PreparedStatement psHapus = conn.prepareStatement(sqlHapus)) {
                psHapus.setInt(1, idBuku);
                return psHapus.executeUpdate() > 0;
            }
        }
    }
}
