package com.kelaspvd.miniperpus.dao;

import com.kelaspvd.miniperpus.database.DatabaseConnection;
import com.kelaspvd.miniperpus.model.Kunjungan;
import com.kelaspvd.miniperpus.model.Pilihan;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk pengelolaan jadwal kunjungan mobil perpustakaan keliling.
 */
public class KunjunganDAO {

    public List<Pilihan> daftarLokasi() throws SQLException {
        List<Pilihan> daftar = new ArrayList<>();
        String sql = "SELECT id_lokasi, nama_lokasi, desa FROM lokasi ORDER BY nama_lokasi";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Pilihan(
                        rs.getInt("id_lokasi"),
                        rs.getString("nama_lokasi") + " - " + rs.getString("desa")
                ));
            }
        }
        return daftar;
    }

    public List<Kunjungan> semua(String statusFilter) throws SQLException {
        List<Kunjungan> daftar = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT k.id_kunjungan, k.tanggal, l.nama_lokasi, l.desa, "
                        + "u.nama_lengkap AS petugas, k.status "
                        + "FROM kunjungan k "
                        + "JOIN lokasi l ON k.id_lokasi = l.id_lokasi "
                        + "JOIN users u ON k.id_petugas = u.id_user ");
        boolean adaFilter = statusFilter != null && !statusFilter.isBlank() && !"Semua".equalsIgnoreCase(statusFilter);
        if (adaFilter) {
            sql.append("WHERE k.status = ? ");
        }
        sql.append("ORDER BY k.tanggal DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (adaFilter) {
                ps.setString(1, statusFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new Kunjungan(
                            rs.getInt("id_kunjungan"),
                            rs.getDate("tanggal").toLocalDate(),
                            rs.getString("nama_lokasi"),
                            rs.getString("desa"),
                            rs.getString("petugas"),
                            rs.getString("status")
                    ));
                }
            }
        }
        return daftar;
    }

    public boolean sudahAda(int idLokasi, LocalDate tanggal) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kunjungan WHERE id_lokasi = ? AND tanggal = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLokasi);
            ps.setDate(2, Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void tambah(int idLokasi, LocalDate tanggal, int idPetugas) throws SQLException {
        String sql = "INSERT INTO kunjungan (id_lokasi, tanggal, id_petugas) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLokasi);
            ps.setDate(2, Date.valueOf(tanggal));
            ps.setInt(3, idPetugas);
            ps.executeUpdate();
        }
    }

    public boolean ubahStatus(int idKunjungan, String statusBaru) throws SQLException {
        String sql = "UPDATE kunjungan SET status = ? WHERE id_kunjungan = ? AND status = 'TERJADWAL'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, idKunjungan);
            return ps.executeUpdate() > 0;
        }
    }
}
