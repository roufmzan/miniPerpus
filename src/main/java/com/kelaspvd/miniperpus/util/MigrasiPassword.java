package com.kelaspvd.miniperpus.util;

import com.kelaspvd.miniperpus.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Program sekali jalan untuk memigrasikan password teks biasa di database menjadi hash BCrypt.
 */
public class MigrasiPassword {

    public static void main(String[] args) {
        String sqlAmbil = "SELECT id_user, username, password FROM users";
        String sqlUbah = "UPDATE users SET password = ? WHERE id_user = ?";
        int diubah = 0;
        int dilewati = 0;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ambil = conn.prepareStatement(sqlAmbil);
             PreparedStatement ubah = conn.prepareStatement(sqlUbah);
             ResultSet rs = ambil.executeQuery()) {

            while (rs.next()) {
                String password = rs.getString("password");
                if (PasswordUtil.sudahHash(password)) {
                    dilewati++;
                    continue;
                }
                ubah.setString(1, PasswordUtil.hash(password));
                ubah.setInt(2, rs.getInt("id_user"));
                ubah.executeUpdate();
                System.out.println("Di-hash : " + rs.getString("username"));
                diubah++;
            }
        } catch (SQLException e) {
            System.out.println("GAGAL: " + e.getMessage());
            return;
        }
        System.out.println("Selesai. Di-hash: " + diubah + ", dilewati (sudah hash): " + dilewati);
    }
}
