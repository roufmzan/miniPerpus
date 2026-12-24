package com.kelaspvd.miniperpus.dao;

import com.kelaspvd.miniperpus.database.DatabaseConnection;
import com.kelaspvd.miniperpus.model.Ringkasan;
import com.kelaspvd.miniperpus.util.TanggalUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO untuk memuat ringkasan metrik halaman Beranda.
 */
public class BerandaDAO {

    public Ringkasan ambilRingkasan() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            int[] buku = duaAngka(conn, "SELECT COUNT(*), COALESCE(SUM(stok), 0) FROM buku");
            int[] pinjam = duaAngka(conn,
                    "SELECT COALESCE(SUM(status = 'DIPINJAM'), 0), "
                            + "COALESCE(SUM(status = 'DIPINJAM' AND jatuh_tempo < CURDATE()), 0) "
                            + "FROM peminjaman");
            String hariIni = satuTeks(conn,
                    "SELECT GROUP_CONCAT(l.nama_lokasi SEPARATOR ', ') "
                            + "FROM kunjungan k JOIN lokasi l ON k.id_lokasi = l.id_lokasi "
                            + "WHERE k.tanggal = CURDATE() AND k.status = 'TERJADWAL'");

            String berikut = null;
            String sql = "SELECT k.tanggal, l.nama_lokasi FROM kunjungan k "
                    + "JOIN lokasi l ON k.id_lokasi = l.id_lokasi "
                    + "WHERE k.tanggal > CURDATE() AND k.status = 'TERJADWAL' "
                    + "ORDER BY k.tanggal LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String tgl = TanggalUtil.panjang(rs.getDate("tanggal").toLocalDate());
                    berikut = rs.getString("nama_lokasi") + " (" + tgl + ")";
                }
            }

            return new Ringkasan(
                    buku[0], buku[1], pinjam[0], pinjam[1],
                    hariIni == null ? "Tidak ada" : hariIni,
                    berikut == null ? "Belum dijadwalkan" : berikut
            );
        }
    }

    private int[] duaAngka(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new int[]{rs.getInt(1), rs.getInt(2)};
        }
    }

    private String satuTeks(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : null;
        }
    }
}
