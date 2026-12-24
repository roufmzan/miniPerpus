package com.kelaspvd.miniperpus.dao;

import com.kelaspvd.miniperpus.database.DatabaseConnection;
import com.kelaspvd.miniperpus.model.LogAktivitas;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DAO untuk mencatat dan membaca riwayat aktivitas sistem (tabel log_aktivitas).
 */
public class LogDAO {

    private static final Logger LOG = Logger.getLogger(LogDAO.class.getName());

    public static void catat(Integer idUser, String aksi, String keterangan) {
        String sql = "INSERT INTO log_aktivitas (id_user, aksi, keterangan) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (idUser == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, idUser);
            }
            ps.setString(2, aksi);
            ps.setString(3, keterangan);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Gagal mencatat log aktivitas", e);
        }
    }

    public List<LogAktivitas> cariLog(LocalDate dari, LocalDate sampai, String aksi, String keyword)
            throws SQLException {
        List<LogAktivitas> daftar = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT l.id_log, l.waktu, COALESCE(CONCAT(u.nama_lengkap, ' (', u.username, ')'), 'Anonim') AS user_tampil, "
                        + "l.aksi, COALESCE(l.keterangan, '-') AS keterangan "
                        + "FROM log_aktivitas l LEFT JOIN users u ON l.id_user = u.id_user WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (dari != null) {
            sql.append("AND DATE(l.waktu) >= ? ");
            params.add(Date.valueOf(dari));
        }
        if (sampai != null) {
            sql.append("AND DATE(l.waktu) <= ? ");
            params.add(Date.valueOf(sampai));
        }
        if (aksi != null && !aksi.isBlank() && !"Semua".equalsIgnoreCase(aksi)) {
            sql.append("AND l.aksi = ? ");
            params.add(aksi);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (u.nama_lengkap LIKE ? OR u.username LIKE ? OR l.aksi LIKE ? OR l.keterangan LIKE ?) ");
            String pola = "%" + keyword.trim() + "%";
            params.add(pola);
            params.add(pola);
            params.add(pola);
            params.add(pola);
        }
        sql.append("ORDER BY l.waktu DESC, l.id_log DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("waktu");
                    daftar.add(new LogAktivitas(
                            rs.getInt("id_log"),
                            ts != null ? ts.toLocalDateTime() : null,
                            rs.getString("user_tampil"),
                            rs.getString("aksi"),
                            rs.getString("keterangan")
                    ));
                }
            }
        }
        return daftar;
    }

    public List<String> daftarAksiUnik() throws SQLException {
        List<String> daftar = new ArrayList<>();
        String sql = "SELECT DISTINCT aksi FROM log_aktivitas ORDER BY aksi";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(rs.getString("aksi"));
            }
        }
        return daftar;
    }
}
