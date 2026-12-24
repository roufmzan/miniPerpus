package com.kelaspvd.miniperpus.service;

import com.kelaspvd.miniperpus.model.Akun;
import com.kelaspvd.miniperpus.model.Anggota;
import com.kelaspvd.miniperpus.model.Buku;
import com.kelaspvd.miniperpus.model.Kunjungan;
import com.kelaspvd.miniperpus.model.LaporanItem;
import com.kelaspvd.miniperpus.model.LaporanLokasiItem;
import com.kelaspvd.miniperpus.model.LogAktivitas;
import com.kelaspvd.miniperpus.model.Lokasi;
import com.kelaspvd.miniperpus.model.PeminjamanAktif;
import com.kelaspvd.miniperpus.model.Pilihan;
import com.kelaspvd.miniperpus.model.Ringkasan;
import com.kelaspvd.miniperpus.model.User;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Kontrak layanan data untuk seluruh modul Mini Perpustakaan Keliling.
 * Memudahkan integrasi antara lapisan UI (frontend) dengan data simulasi maupun DAO MySQL.
 */
public interface PerpusService {

    // ===== Autentikasi & Log Aktivitas =====
    Akun cariAkun(String username) throws SQLException;

    boolean catatGagal(int idUser, int gagalSebelumnya) throws SQLException;

    void catatBerhasil(int idUser) throws SQLException;

    String ambilHash(int idUser) throws SQLException;

    void simpanPasswordBaru(int idUser, String hashBaru) throws SQLException;

    void catatLog(Integer idUser, String aksi, String keterangan);

    List<LogAktivitas> daftarLog(LocalDate dari, LocalDate sampai, String aksiFilter, String keyword) throws SQLException;

    List<String> daftarAksiLog() throws SQLException;

    // ===== Beranda =====
    Ringkasan ambilRingkasan() throws SQLException;

    // ===== Data Buku =====
    List<Buku> semuaBuku(String keyword) throws SQLException;

    boolean kodeBukuSudahAda(String kodeBuku, Integer excludeId) throws SQLException;

    void tambahBuku(String kodeBuku, String judul, String pengarang, int tahunTerbit, int stok) throws SQLException;

    void ubahBuku(int idBuku, String kodeBuku, String judul, String pengarang, int tahunTerbit, int stok) throws SQLException;

    boolean hapusBuku(int idBuku) throws SQLException;

    // ===== Data Lokasi (Tugas 15 No. 1) =====
    List<Lokasi> semuaLokasi(String keyword) throws SQLException;

    boolean namaLokasiSudahAda(String namaLokasi, Integer excludeId) throws SQLException;

    void tambahLokasi(String namaLokasi, String desa, String kecamatan, String kontak) throws SQLException;

    void ubahLokasi(int idLokasi, String namaLokasi, String desa, String kecamatan, String kontak) throws SQLException;

    boolean hapusLokasi(int idLokasi) throws SQLException;

    // ===== Data User & Reset Password (Tugas 15 No. 5) =====
    List<User> semuaUser(String keyword, String roleFilter) throws SQLException;

    boolean usernameSudahAda(String username, Integer excludeId) throws SQLException;

    String tambahUser(String namaLengkap, String username, String role) throws SQLException;

    void ubahUser(int idUser, String namaLengkap, String username, String role) throws SQLException;

    boolean hapusUser(int idUser) throws SQLException;

    String resetPasswordUser(int idUser) throws SQLException;

    // ===== Data Anggota Warga (Tugas 15 No. 7) =====
    List<Anggota> semuaAnggota(String keyword, String lokasiFilter) throws SQLException;

    String daftarAnggotaBaru(String namaLengkap, String username, String lokasiDaftar, String kontak, String alamat) throws SQLException;

    void ubahAnggota(int idUser, String namaLengkap, String username, String lokasiDaftar, String kontak, String alamat) throws SQLException;

    boolean hapusAnggota(int idUser) throws SQLException;

    // ===== Jadwal Kunjungan =====
    List<Pilihan> daftarLokasiPilihan() throws SQLException;

    List<Kunjungan> semuaKunjungan(String statusFilter) throws SQLException;

    boolean kunjunganSudahAda(int idLokasi, LocalDate tanggal) throws SQLException;

    void tambahKunjungan(int idLokasi, LocalDate tanggal, int idPetugas) throws SQLException;

    boolean ubahStatusKunjungan(int idKunjungan, String statusBaru) throws SQLException;

    // ===== Peminjaman & Pengembalian + Denda (Tugas 15 No. 4) =====
    List<Pilihan> daftarKunjunganAktif() throws SQLException;

    List<Pilihan> daftarAnggotaPilihan() throws SQLException;

    List<Pilihan> daftarBukuTersedia() throws SQLException;

    List<PeminjamanAktif> daftarPeminjamanAktif() throws SQLException;

    int jumlahPinjamanAktif(int idAnggota) throws SQLException;

    boolean pinjamBuku(int idKunjungan, int idAnggota, int idBuku) throws SQLException;

    long kembalikanBuku(int idPinjam, int idBuku) throws SQLException;

    // ===== Laporan Peminjaman & Laporan per Lokasi (Tugas 15 No. 3) =====
    List<LaporanItem> laporanPeminjaman(LocalDate dari, LocalDate sampai, String statusFilter, String keyword) throws SQLException;

    List<LaporanLokasiItem> laporanPerLokasi(int bulan, int tahun) throws SQLException;
}
