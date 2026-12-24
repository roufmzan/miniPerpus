package com.kelaspvd.miniperpus.service;

import com.kelaspvd.miniperpus.dao.AnggotaDAO;
import com.kelaspvd.miniperpus.dao.AuthDAO;
import com.kelaspvd.miniperpus.dao.BerandaDAO;
import com.kelaspvd.miniperpus.dao.BukuDAO;
import com.kelaspvd.miniperpus.dao.KunjunganDAO;
import com.kelaspvd.miniperpus.dao.LaporanDAO;
import com.kelaspvd.miniperpus.dao.LogDAO;
import com.kelaspvd.miniperpus.dao.LokasiDAO;
import com.kelaspvd.miniperpus.dao.PeminjamanDAO;
import com.kelaspvd.miniperpus.dao.UserDAO;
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
 * Implementasi PerpusService yang terhubung langsung ke database MySQL via DAO.
 */
public class JdbcPerpusService implements PerpusService {

    private final AuthDAO authDAO = new AuthDAO();
    private final LogDAO logDAO = new LogDAO();
    private final BerandaDAO berandaDAO = new BerandaDAO();
    private final BukuDAO bukuDAO = new BukuDAO();
    private final LokasiDAO lokasiDAO = new LokasiDAO();
    private final UserDAO userDAO = new UserDAO();
    private final AnggotaDAO anggotaDAO = new AnggotaDAO();
    private final KunjunganDAO kunjunganDAO = new KunjunganDAO();
    private final PeminjamanDAO peminjamanDAO = new PeminjamanDAO();
    private final LaporanDAO laporanDAO = new LaporanDAO();

    @Override
    public Akun cariAkun(String username) throws SQLException {
        return authDAO.cariAkun(username);
    }

    @Override
    public boolean catatGagal(int idUser, int gagalSebelumnya) throws SQLException {
        return authDAO.catatGagal(idUser, gagalSebelumnya);
    }

    @Override
    public void catatBerhasil(int idUser) throws SQLException {
        authDAO.catatBerhasil(idUser);
    }

    @Override
    public String ambilHash(int idUser) throws SQLException {
        return authDAO.ambilHash(idUser);
    }

    @Override
    public void simpanPasswordBaru(int idUser, String hashBaru) throws SQLException {
        authDAO.simpanPasswordBaru(idUser, hashBaru);
    }

    @Override
    public void catatLog(Integer idUser, String aksi, String keterangan) {
        LogDAO.catat(idUser, aksi, keterangan);
    }

    @Override
    public List<LogAktivitas> daftarLog(LocalDate dari, LocalDate sampai, String aksiFilter, String keyword)
            throws SQLException {
        return logDAO.cariLog(dari, sampai, aksiFilter, keyword);
    }

    @Override
    public List<String> daftarAksiLog() throws SQLException {
        return logDAO.daftarAksiUnik();
    }

    @Override
    public Ringkasan ambilRingkasan() throws SQLException {
        return berandaDAO.ambilRingkasan();
    }

    @Override
    public List<Buku> semuaBuku(String keyword) throws SQLException {
        return bukuDAO.cari(keyword);
    }

    @Override
    public boolean kodeBukuSudahAda(String kodeBuku, Integer excludeId) throws SQLException {
        return bukuDAO.kodeSudahAda(kodeBuku, excludeId);
    }

    @Override
    public void tambahBuku(String kodeBuku, String judul, String pengarang, int tahunTerbit, int stok)
            throws SQLException {
        bukuDAO.tambah(kodeBuku, judul, pengarang, tahunTerbit, stok);
    }

    @Override
    public void ubahBuku(int idBuku, String kodeBuku, String judul, String pengarang, int tahunTerbit, int stok)
            throws SQLException {
        bukuDAO.ubah(idBuku, kodeBuku, judul, pengarang, tahunTerbit, stok);
    }

    @Override
    public boolean hapusBuku(int idBuku) throws SQLException {
        return bukuDAO.hapus(idBuku);
    }

    @Override
    public List<Lokasi> semuaLokasi(String keyword) throws SQLException {
        return lokasiDAO.cari(keyword);
    }

    @Override
    public boolean namaLokasiSudahAda(String namaLokasi, Integer excludeId) throws SQLException {
        return lokasiDAO.namaSudahAda(namaLokasi, excludeId);
    }

    @Override
    public void tambahLokasi(String namaLokasi, String desa, String kecamatan, String kontak) throws SQLException {
        lokasiDAO.tambah(namaLokasi, desa, kecamatan, kontak);
    }

    @Override
    public void ubahLokasi(int idLokasi, String namaLokasi, String desa, String kecamatan, String kontak)
            throws SQLException {
        lokasiDAO.ubah(idLokasi, namaLokasi, desa, kecamatan, kontak);
    }

    @Override
    public boolean hapusLokasi(int idLokasi) throws SQLException {
        return lokasiDAO.hapus(idLokasi);
    }

    @Override
    public List<User> semuaUser(String keyword, String roleFilter) throws SQLException {
        return userDAO.cari(keyword, roleFilter);
    }

    @Override
    public boolean usernameSudahAda(String username, Integer excludeId) throws SQLException {
        return userDAO.usernameSudahAda(username, excludeId);
    }

    @Override
    public String tambahUser(String namaLengkap, String username, String role) throws SQLException {
        return userDAO.tambah(namaLengkap, username, role);
    }

    @Override
    public void ubahUser(int idUser, String namaLengkap, String username, String role) throws SQLException {
        userDAO.ubah(idUser, namaLengkap, username, role);
    }

    @Override
    public boolean hapusUser(int idUser) throws SQLException {
        return userDAO.hapus(idUser);
    }

    @Override
    public String resetPasswordUser(int idUser) throws SQLException {
        return userDAO.resetPassword(idUser);
    }

    @Override
    public List<Anggota> semuaAnggota(String keyword, String lokasiFilter) throws SQLException {
        List<Anggota> semua = anggotaDAO.cari(keyword);
        if (lokasiFilter == null || lokasiFilter.isBlank() || "Semua Lokasi".equalsIgnoreCase(lokasiFilter)) {
            return semua;
        }
        return semua.stream()
                .filter(a -> lokasiFilter.equalsIgnoreCase(a.lokasiDaftar()))
                .toList();
    }

    @Override
    public String daftarAnggotaBaru(String namaLengkap, String username, String lokasiDaftar,
                                    String kontak, String alamat) throws SQLException {
        return anggotaDAO.daftarBaru(namaLengkap, username);
    }

    @Override
    public void ubahAnggota(int idUser, String namaLengkap, String username, String lokasiDaftar,
                            String kontak, String alamat) throws SQLException {
        anggotaDAO.ubah(idUser, namaLengkap, username);
    }

    @Override
    public boolean hapusAnggota(int idUser) throws SQLException {
        return anggotaDAO.hapus(idUser);
    }

    @Override
    public List<Pilihan> daftarLokasiPilihan() throws SQLException {
        return kunjunganDAO.daftarLokasi();
    }

    @Override
    public List<Kunjungan> semuaKunjungan(String statusFilter) throws SQLException {
        return kunjunganDAO.semua(statusFilter);
    }

    @Override
    public boolean kunjunganSudahAda(int idLokasi, LocalDate tanggal) throws SQLException {
        return kunjunganDAO.sudahAda(idLokasi, tanggal);
    }

    @Override
    public void tambahKunjungan(int idLokasi, LocalDate tanggal, int idPetugas) throws SQLException {
        kunjunganDAO.tambah(idLokasi, tanggal, idPetugas);
    }

    @Override
    public boolean ubahStatusKunjungan(int idKunjungan, String statusBaru) throws SQLException {
        return kunjunganDAO.ubahStatus(idKunjungan, statusBaru);
    }

    @Override
    public List<Pilihan> daftarKunjunganAktif() throws SQLException {
        return peminjamanDAO.daftarKunjunganAktif();
    }

    @Override
    public List<Pilihan> daftarAnggotaPilihan() throws SQLException {
        return peminjamanDAO.daftarAnggota();
    }

    @Override
    public List<Pilihan> daftarBukuTersedia() throws SQLException {
        return peminjamanDAO.daftarBukuTersedia();
    }

    @Override
    public List<PeminjamanAktif> daftarPeminjamanAktif() throws SQLException {
        return peminjamanDAO.daftarAktif();
    }

    @Override
    public int jumlahPinjamanAktif(int idAnggota) throws SQLException {
        return peminjamanDAO.jumlahPinjamanAktif(idAnggota);
    }

    @Override
    public boolean pinjamBuku(int idKunjungan, int idAnggota, int idBuku) throws SQLException {
        return peminjamanDAO.pinjam(idKunjungan, idAnggota, idBuku);
    }

    @Override
    public long kembalikanBuku(int idPinjam, int idBuku) throws SQLException {
        return peminjamanDAO.kembalikan(idPinjam, idBuku);
    }

    @Override
    public List<LaporanItem> laporanPeminjaman(LocalDate dari, LocalDate sampai, String statusFilter, String keyword)
            throws SQLException {
        return laporanDAO.laporanPeminjaman(dari, sampai, statusFilter, keyword);
    }

    @Override
    public List<LaporanLokasiItem> laporanPerLokasi(int bulan, int tahun) throws SQLException {
        return laporanDAO.laporanPerLokasi(bulan, tahun);
    }
}
