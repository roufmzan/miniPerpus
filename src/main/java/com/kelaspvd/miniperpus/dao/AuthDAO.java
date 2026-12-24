package com.kelaspvd.miniperpus.dao;

import com.kelaspvd.miniperpus.database.DatabaseConnection;
import com.kelaspvd.miniperpus.model.Akun;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO untuk autentikasi login, penguncian akun, dan pembaruan password.
 */
public class AuthDAO {

    public static final int BATAS_GAGAL = 3;
    public static final int MENIT_KUNCI = 5;

    public Akun cariAkun(String username) throws SQLException {
        String sql = "SELECT id_user, nama_lengkap, username, role, password, "
                + "wajib_ganti_pw, gagal_login, "
                + "(terkunci_sampai > NOW()) AS terkunci, "
                + "DATE_FORMAT(terkunci_sampai, '%H:%i') AS jam_buka "
                + "FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Akun(
                        rs.getInt("id_user"),
                        rs.getString("nama_lengkap"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getString("password"),
                        rs.getBoolean("wajib_ganti_pw"),
                        rs.getInt("gagal_login"),
                        rs.getBoolean("terkunci"),
                        rs.getString("jam_buka")
                );
            }
        }
    }

    public boolean catatGagal(int idUser, int gagalSebelumnya) throws SQLException {
        int gagal = gagalSebelumnya + 1;
        boolean kunci = gagal >= BATAS_GAGAL;
        String sql = kunci
                ? "UPDATE users SET gagal_login = 0, "
                + "terkunci_sampai = NOW() + INTERVAL " + MENIT_KUNCI + " MINUTE WHERE id_user = ?"
                : "UPDATE users SET gagal_login = " + gagal + " WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.executeUpdate();
        }
        return kunci;
    }

    public void catatBerhasil(int idUser) throws SQLException {
        String sql = "UPDATE users SET gagal_login = 0, terkunci_sampai = NULL, "
                + "login_terakhir = NOW() WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.executeUpdate();
        }
    }

    public String ambilHash(int idUser) throws SQLException {
        String sql = "SELECT password FROM users WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("password") : null;
            }
        }
    }

    public void simpanPasswordBaru(int idUser, String hashBaru) throws SQLException {
        String sql = "UPDATE users SET password = ?, wajib_ganti_pw = 0 WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashBaru);
            ps.setInt(2, idUser);
            ps.executeUpdate();
        }
    }
}
