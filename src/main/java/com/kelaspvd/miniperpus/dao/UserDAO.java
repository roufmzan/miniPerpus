package com.kelaspvd.miniperpus.dao;

import com.kelaspvd.miniperpus.database.DatabaseConnection;
import com.kelaspvd.miniperpus.model.User;
import com.kelaspvd.miniperpus.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pengelolaan akun pengguna dan reset password sementara (Tugas 15 No. 5).
 */
public class UserDAO {

    public List<User> cari(String keyword, String roleFilter) throws SQLException {
        List<User> daftar = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id_user, nama_lengkap, username, role, wajib_ganti_pw, "
                        + "(terkunci_sampai > NOW()) AS terkunci, login_terakhir "
                        + "FROM users WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (roleFilter != null && !roleFilter.isBlank() && !"Semua".equalsIgnoreCase(roleFilter)) {
            sql.append("AND role = ? ");
            params.add(roleFilter);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (nama_lengkap LIKE ? OR username LIKE ?) ");
            String pola = "%" + keyword.trim() + "%";
            params.add(pola);
            params.add(pola);
        }
        sql.append("ORDER BY FIELD(role, 'admin', 'petugas', 'anggota'), nama_lengkap");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("login_terakhir");
                    daftar.add(new User(
                            rs.getInt("id_user"),
                            rs.getString("nama_lengkap"),
                            rs.getString("username"),
                            rs.getString("role"),
                            rs.getBoolean("wajib_ganti_pw"),
                            rs.getBoolean("terkunci"),
                            ts != null ? ts.toLocalDateTime() : null
                    ));
                }
            }
        }
        return daftar;
    }

    public boolean usernameSudahAda(String username, Integer excludeId) throws SQLException {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM users WHERE username = ?"
                : "SELECT COUNT(*) FROM users WHERE username = ? AND id_user <> ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public String tambah(String namaLengkap, String username, String role) throws SQLException {
        String sementara = PasswordUtil.buatSementara();
        String sql = "INSERT INTO users (nama_lengkap, username, password, role, wajib_ganti_pw) "
                + "VALUES (?, ?, ?, ?, 1)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaLengkap);
            ps.setString(2, username);
            ps.setString(3, PasswordUtil.hash(sementara));
            ps.setString(4, role);
            ps.executeUpdate();
        }
        return sementara;
    }

    public void ubah(int idUser, String namaLengkap, String username, String role) throws SQLException {
        String sql = "UPDATE users SET nama_lengkap = ?, username = ?, role = ? WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaLengkap);
            ps.setString(2, username);
            ps.setString(3, role);
            ps.setInt(4, idUser);
            ps.executeUpdate();
        }
    }

    public String resetPassword(int idUser) throws SQLException {
        String sementara = PasswordUtil.buatSementara();
        String sql = "UPDATE users SET password = ?, wajib_ganti_pw = 1, gagal_login = 0, "
                + "terkunci_sampai = NULL WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(sementara));
            ps.setInt(2, idUser);
            ps.executeUpdate();
        }
        return sementara;
    }

    public boolean hapus(int idUser) throws SQLException {
        String sqlCekPinjam = "SELECT COUNT(*) FROM peminjaman WHERE id_user = ?";
        String sqlCekKunjungan = "SELECT COUNT(*) FROM kunjungan WHERE id_petugas = ?";
        String sqlHapus = "DELETE FROM users WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps1 = conn.prepareStatement(sqlCekPinjam);
                 PreparedStatement ps2 = conn.prepareStatement(sqlCekKunjungan)) {
                ps1.setInt(1, idUser);
                try (ResultSet rs = ps1.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) return false;
                }
                ps2.setInt(1, idUser);
                try (ResultSet rs = ps2.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) return false;
                }
            }
            try (PreparedStatement psHapus = conn.prepareStatement(sqlHapus)) {
                psHapus.setInt(1, idUser);
                return psHapus.executeUpdate() > 0;
            }
        }
    }
}
