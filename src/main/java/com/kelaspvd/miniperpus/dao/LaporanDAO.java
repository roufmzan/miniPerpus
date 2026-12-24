package com.kelaspvd.miniperpus.dao;

import com.kelaspvd.miniperpus.database.DatabaseConnection;
import com.kelaspvd.miniperpus.model.LaporanItem;
import com.kelaspvd.miniperpus.model.LaporanLokasiItem;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk Laporan Peminjaman (Pertemuan 13) dan Laporan per Lokasi Bulanan (Tugas 15 No. 3).
 */
public class LaporanDAO {

    public List<LaporanItem> laporanPeminjaman(LocalDate dari, LocalDate sampai, String statusFilter, String keyword)
            throws SQLException {
        List<LaporanItem> daftar = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT p.id_pinjam, b.judul, u.nama_lengkap, COALESCE(l.nama_lokasi, '-') AS lokasi, "
                        + "p.tgl_pinjam, p.jatuh_tempo, p.tgl_kembali, p.status, COALESCE(p.denda, 0) AS denda "
                        + "FROM peminjaman p "
                        + "JOIN buku b ON p.id_buku = b.id_buku "
                        + "JOIN users u ON p.id_user = u.id_user "
                        + "LEFT JOIN kunjungan k ON p.id_kunjungan = k.id_kunjungan "
                        + "LEFT JOIN lokasi l ON k.id_lokasi = l.id_lokasi "
                        + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (dari != null) {
            sql.append("AND p.tgl_pinjam >= ? ");
            params.add(Date.valueOf(dari));
        }
        if (sampai != null) {
            sql.append("AND p.tgl_pinjam <= ? ");
            params.add(Date.valueOf(sampai));
        }
        if ("TERLAMBAT".equalsIgnoreCase(statusFilter)) {
            sql.append("AND p.status = 'DIPINJAM' AND p.jatuh_tempo < CURDATE() ");
        } else if (statusFilter != null && !statusFilter.isBlank() && !"Semua".equalsIgnoreCase(statusFilter)) {
            sql.append("AND p.status = ? ");
            params.add(statusFilter);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (b.judul LIKE ? OR u.nama_lengkap LIKE ? OR l.nama_lokasi LIKE ?) ");
            String pola = "%" + keyword.trim() + "%";
            params.add(pola);
            params.add(pola);
            params.add(pola);
        }
        sql.append("ORDER BY p.tgl_pinjam DESC, p.id_pinjam DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date tglKembali = rs.getDate("tgl_kembali");
                    daftar.add(new LaporanItem(
                            rs.getInt("id_pinjam"),
                            rs.getString("judul"),
                            rs.getString("nama_lengkap"),
                            rs.getString("lokasi"),
                            rs.getDate("tgl_pinjam").toLocalDate(),
                            rs.getDate("jatuh_tempo").toLocalDate(),
                            tglKembali != null ? tglKembali.toLocalDate() : null,
                            rs.getString("status"),
                            rs.getLong("denda")
                    ));
                }
            }
        }
        return daftar;
    }

    /**
     * Tugas 15 No. 3: JOIN peminjaman, kunjungan, lokasi, lalu GROUP BY lokasi dalam satu bulan.
     */
    public List<LaporanLokasiItem> laporanPerLokasi(int bulan, int tahun) throws SQLException {
        List<LaporanLokasiItem> daftar = new ArrayList<>();
        String sql = "SELECT l.nama_lokasi, l.desa, l.kecamatan, "
                + "COUNT(DISTINCT k.id_kunjungan) AS jumlah_kunjungan, "
                + "COUNT(p.id_pinjam) AS jumlah_peminjaman, "
                + "COALESCE(SUM(CASE WHEN p.status = 'DIPINJAM' THEN 1 ELSE 0 END), 0) AS sedang_dipinjam, "
                + "COALESCE(SUM(CASE WHEN p.status = 'KEMBALI' THEN 1 ELSE 0 END), 0) AS sudah_kembali, "
                + "COALESCE(SUM(COALESCE(p.denda, 0)), 0) AS total_denda "
                + "FROM peminjaman p "
                + "JOIN kunjungan k ON p.id_kunjungan = k.id_kunjungan "
                + "JOIN lokasi l ON k.id_lokasi = l.id_lokasi "
                + "WHERE MONTH(p.tgl_pinjam) = ? AND YEAR(p.tgl_pinjam) = ? "
                + "GROUP BY l.id_lokasi, l.nama_lokasi, l.desa, l.kecamatan "
                + "ORDER BY jumlah_peminjaman DESC, l.nama_lokasi ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bulan);
            ps.setInt(2, tahun);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new LaporanLokasiItem(
                            rs.getString("nama_lokasi"),
                            rs.getString("desa"),
                            rs.getString("kecamatan"),
                            rs.getInt("jumlah_kunjungan"),
                            rs.getInt("jumlah_peminjaman"),
                            rs.getInt("sedang_dipinjam"),
                            rs.getInt("sudah_kembali"),
                            rs.getLong("total_denda")
                    ));
                }
            }
        }
        return daftar;
    }
}
