package com.kelaspvd.miniperpus.dao;

import com.kelaspvd.miniperpus.database.DatabaseConnection;
import com.kelaspvd.miniperpus.model.Anggota;
import com.kelaspvd.miniperpus.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pengelolaan warga dengan role anggota (Tugas 15 No. 7).
 */
public class AnggotaDAO {

    public List<Anggota> cari(String keyword) throws SQLException {
        List<Anggota> daftar = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT u.id_user, u.nama_lengkap, u.username, "
                        + "COALESCE((SELECT l.nama_lokasi FROM peminjaman p "
                        + "          JOIN kunjungan k ON p.id_kunjungan = k.id_kunjungan "
                        + "          JOIN lokasi l ON k.id_lokasi = l.id_lokasi "
                        + "          WHERE p.id_user = u.id_user ORDER BY p.id_pinjam DESC LIMIT 1), '-') AS lokasi_terakhir, "
                        + "(SELECT COUNT(*) FROM peminjaman p WHERE p.id_user = u.id_user AND p.status = 'DIPINJAM') AS aktif "
                        + "FROM users u WHERE u.role = 'anggota' ");
        boolean adaCari = keyword != null && !keyword.isBlank();
        if (adaCari) {
            sql.append("AND (u.nama_lengkap LIKE ? OR u.username LIKE ?) ");
        }
        sql.append("ORDER BY u.nama_lengkap");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (adaCari) {
                String pola = "%" + keyword.trim() + "%";
                ps.setString(1, pola);
                ps.setString(2, pola);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new Anggota(
                            rs.getInt("id_user"),
                            rs.getString("nama_lengkap"),
                            rs.getString("username"),
                            rs.getString("lokasi_terakhir"),
                            "-",
                            "-",
                            rs.getInt("aktif"),
                            LocalDate.now()
                    ));
                }
            }
        }
        return daftar;
    }

    public String daftarBaru(String namaLengkap, String username) throws SQLException {
        String sementara = PasswordUtil.buatSementara();
        String sql = "INSERT INTO users (nama_lengkap, username, password, role, wajib_ganti_pw) "
                + "VALUES (?, ?, ?, 'anggota', 1)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaLengkap);
            ps.setString(2, username);
            ps.setString(3, PasswordUtil.hash(sementara));
            ps.executeUpdate();
        }
        return sementara;
    }

    public void ubah(int idUser, String namaLengkap, String username) throws SQLException {
        String sql = "UPDATE users SET nama_lengkap = ?, username = ? WHERE id_user = ? AND role = 'anggota'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaLengkap);
            ps.setString(2, username);
            ps.setInt(3, idUser);
            ps.executeUpdate();
        }
    }

    public boolean hapus(int idUser) throws SQLException {
        String sqlCek = "SELECT COUNT(*) FROM peminjaman WHERE id_user = ?";
        String sqlHapus = "DELETE FROM users WHERE id_user = ? AND role = 'anggota'";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement psCek = conn.prepareStatement(sqlCek)) {
                psCek.setInt(1, idUser);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return false;
                    }
                }
            }
            try (PreparedStatement psHapus = conn.prepareStatement(sqlHapus)) {
                psHapus.setInt(1, idUser);
                return psHapus.executeUpdate() > 0;
            }
        }
    }
}
