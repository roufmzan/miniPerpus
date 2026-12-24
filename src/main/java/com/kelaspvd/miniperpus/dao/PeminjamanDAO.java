package com.kelaspvd.miniperpus.dao;

import com.kelaspvd.miniperpus.database.DatabaseConnection;
import com.kelaspvd.miniperpus.model.PeminjamanAktif;
import com.kelaspvd.miniperpus.model.Pilihan;
import com.kelaspvd.miniperpus.util.TanggalUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO transaksi peminjaman dan pengembalian buku dengan perhitungan denda keterlambatan.
 */
public class PeminjamanDAO {

    public static final int LAMA_PINJAM_HARI = 14;
    public static final int BATAS_PINJAM = 3;

    public List<Pilihan> daftarKunjunganAktif() throws SQLException {
        List<Pilihan> daftar = new ArrayList<>();
        String sql = "SELECT k.id_kunjungan, k.tanggal, l.nama_lokasi FROM kunjungan k "
                + "JOIN lokasi l ON k.id_lokasi = l.id_lokasi "
                + "WHERE k.status = 'TERJADWAL' AND k.tanggal <= CURDATE() "
                + "ORDER BY k.tanggal DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Pilihan(
                        rs.getInt("id_kunjungan"),
                        TanggalUtil.singkat(rs.getDate("tanggal").toLocalDate())
                                + " " + rs.getString("nama_lokasi")
                ));
            }
        }
        return daftar;
    }

    public List<Pilihan> daftarAnggota() throws SQLException {
        return ambilPilihan("SELECT id_user, CONCAT(nama_lengkap, ' (', username, ')') "
                + "FROM users WHERE role = 'anggota' ORDER BY nama_lengkap");
    }

    public List<Pilihan> daftarBukuTersedia() throws SQLException {
        return ambilPilihan("SELECT id_buku, CONCAT(kode_buku, ' - ', judul, ' (stok ', stok, ')') "
                + "FROM buku WHERE stok > 0 ORDER BY judul");
    }

    private List<Pilihan> ambilPilihan(String sql) throws SQLException {
        List<Pilihan> daftar = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Pilihan(rs.getInt(1), rs.getString(2)));
            }
        }
        return daftar;
    }

    public List<PeminjamanAktif> daftarAktif() throws SQLException {
        List<PeminjamanAktif> daftar = new ArrayList<>();
        String sql = "SELECT p.id_pinjam, p.id_buku, b.judul, u.nama_lengkap, "
                + "COALESCE(l.nama_lokasi, '-') AS lokasi, "
                + "p.tgl_pinjam, p.jatuh_tempo "
                + "FROM peminjaman p "
                + "JOIN buku b ON p.id_buku = b.id_buku "
                + "JOIN users u ON p.id_user = u.id_user "
                + "LEFT JOIN kunjungan k ON p.id_kunjungan = k.id_kunjungan "
                + "LEFT JOIN lokasi l ON k.id_lokasi = l.id_lokasi "
                + "WHERE p.status = 'DIPINJAM' ORDER BY p.jatuh_tempo";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new PeminjamanAktif(
                        rs.getInt("id_pinjam"),
                        rs.getInt("id_buku"),
                        rs.getString("judul"),
                        rs.getString("nama_lengkap"),
                        rs.getString("lokasi"),
                        rs.getDate("tgl_pinjam").toLocalDate(),
                        rs.getDate("jatuh_tempo").toLocalDate()
                ));
            }
        }
        return daftar;
    }

    public int jumlahPinjamanAktif(int idAnggota) throws SQLException {
        String sql = "SELECT COUNT(*) FROM peminjaman WHERE id_user = ? AND status = 'DIPINJAM'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public boolean pinjam(int idKunjungan, int idAnggota, int idBuku) throws SQLException {
        String sqlStok = "UPDATE buku SET stok = stok - 1 WHERE id_buku = ? AND stok > 0";
        String sqlPinjam = "INSERT INTO peminjaman "
                + "(id_buku, id_user, id_kunjungan, tgl_pinjam, jatuh_tempo, status) "
                + "SELECT ?, ?, id_kunjungan, tanggal, "
                + "tanggal + INTERVAL " + LAMA_PINJAM_HARI + " DAY, 'DIPINJAM' "
                + "FROM kunjungan WHERE id_kunjungan = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sqlStok);
                 PreparedStatement ps2 = conn.prepareStatement(sqlPinjam)) {
                ps1.setInt(1, idBuku);
                if (ps1.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
                ps2.setInt(1, idBuku);
                ps2.setInt(2, idAnggota);
                ps2.setInt(3, idKunjungan);
                if (ps2.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /**
     * Mengembalikan buku, menambah stok, dan menyimpan denda keterlambatan Rp500/hari.
     * Mengembalikan nominal denda (>= 0), atau -1 jika sudah dikembalikan sebelumnya.
     */
    public long kembalikan(int idPinjam, int idBuku) throws SQLException {
        String sqlCek = "SELECT GREATEST(0, DATEDIFF(CURDATE(), jatuh_tempo)) * ? AS hitung_denda "
                + "FROM peminjaman WHERE id_pinjam = ? AND status = 'DIPINJAM'";
        String sqlKembali = "UPDATE peminjaman SET status = 'KEMBALI', tgl_kembali = CURDATE(), denda = ? "
                + "WHERE id_pinjam = ? AND status = 'DIPINJAM'";
        String sqlStok = "UPDATE buku SET stok = stok + 1 WHERE id_buku = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long denda = 0L;
                try (PreparedStatement psCek = conn.prepareStatement(sqlCek)) {
                    psCek.setLong(1, PeminjamanAktif.TARIF_DENDA_PER_HARI);
                    psCek.setInt(2, idPinjam);
                    try (ResultSet rs = psCek.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return -1L;
                        }
                        denda = rs.getLong("hitung_denda");
                    }
                }
                try (PreparedStatement ps1 = conn.prepareStatement(sqlKembali);
                     PreparedStatement ps2 = conn.prepareStatement(sqlStok)) {
                    ps1.setLong(1, denda);
                    ps1.setInt(2, idPinjam);
                    if (ps1.executeUpdate() == 0) {
                        conn.rollback();
                        return -1L;
                    }
                    ps2.setInt(1, idBuku);
                    ps2.executeUpdate();
                    conn.commit();
                    return denda;
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
