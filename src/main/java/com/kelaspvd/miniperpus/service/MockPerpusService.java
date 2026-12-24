package com.kelaspvd.miniperpus.service;

import com.kelaspvd.miniperpus.dao.AuthDAO;
import com.kelaspvd.miniperpus.dao.PeminjamanDAO;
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
import com.kelaspvd.miniperpus.util.PasswordUtil;
import com.kelaspvd.miniperpus.util.TanggalUtil;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Implementasi simulasi in-memory lengkap agar seluruh frontend dapat dijalankan dan diuji
 * tanpa memerlukan database MySQL yang aktif.
 */
public class MockPerpusService implements PerpusService {

    private static final String HASH_ADMIN = PasswordUtil.hash("admin123");
    private static final String HASH_SITI = PasswordUtil.hash("siti123");
    private static final String HASH_BUDI = PasswordUtil.hash("budi123");
    private static final String HASH_ANGGOTA = PasswordUtil.hash("anggota123");

    private static final DateTimeFormatter JAM_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private static final class UserData {
        int idUser;
        String namaLengkap;
        String username;
        String hashPassword;
        String role;
        boolean wajibGantiPw;
        int gagalLogin;
        LocalDateTime terkunciSampai;
        LocalDateTime loginTerakhir;
        String lokasiDaftar;
        String kontak;
        String alamat;
        LocalDate tanggalDaftar;

        UserData(int idUser, String namaLengkap, String username, String hashPassword,
                 String role, boolean wajibGantiPw, LocalDateTime loginTerakhir,
                 String lokasiDaftar, String kontak, String alamat, LocalDate tanggalDaftar) {
            this.idUser = idUser;
            this.namaLengkap = namaLengkap;
            this.username = username;
            this.hashPassword = hashPassword;
            this.role = role;
            this.wajibGantiPw = wajibGantiPw;
            this.loginTerakhir = loginTerakhir;
            this.lokasiDaftar = lokasiDaftar;
            this.kontak = kontak;
            this.alamat = alamat;
            this.tanggalDaftar = tanggalDaftar;
        }
    }

    private static final class LokasiData {
        int idLokasi;
        String namaLokasi;
        String desa;
        String kecamatan;
        String kontak;

        LokasiData(int idLokasi, String namaLokasi, String desa, String kecamatan, String kontak) {
            this.idLokasi = idLokasi;
            this.namaLokasi = namaLokasi;
            this.desa = desa;
            this.kecamatan = kecamatan;
            this.kontak = kontak;
        }
    }

    private static final class BukuData {
        int idBuku;
        String kodeBuku;
        String judul;
        String pengarang;
        int tahunTerbit;
        int stok;

        BukuData(int idBuku, String kodeBuku, String judul, String pengarang, int tahunTerbit, int stok) {
            this.idBuku = idBuku;
            this.kodeBuku = kodeBuku;
            this.judul = judul;
            this.pengarang = pengarang;
            this.tahunTerbit = tahunTerbit;
            this.stok = stok;
        }
    }

    private static final class KunjunganData {
        int idKunjungan;
        int idLokasi;
        LocalDate tanggal;
        int idPetugas;
        String status;

        KunjunganData(int idKunjungan, int idLokasi, LocalDate tanggal, int idPetugas, String status) {
            this.idKunjungan = idKunjungan;
            this.idLokasi = idLokasi;
            this.tanggal = tanggal;
            this.idPetugas = idPetugas;
            this.status = status;
        }
    }

    private static final class PinjamData {
        int idPinjam;
        int idBuku;
        int idUser;
        int idKunjungan;
        LocalDate tglPinjam;
        LocalDate jatuhTempo;
        LocalDate tglKembali;
        String status;
        long denda;

        PinjamData(int idPinjam, int idBuku, int idUser, int idKunjungan,
                   LocalDate tglPinjam, LocalDate jatuhTempo, LocalDate tglKembali,
                   String status, long denda) {
            this.idPinjam = idPinjam;
            this.idBuku = idBuku;
            this.idUser = idUser;
            this.idKunjungan = idKunjungan;
            this.tglPinjam = tglPinjam;
            this.jatuhTempo = jatuhTempo;
            this.tglKembali = tglKembali;
            this.status = status;
            this.denda = denda;
        }
    }

    private final List<UserData> users = new ArrayList<>();
    private final List<LokasiData> lokasiList = new ArrayList<>();
    private final List<BukuData> bukuList = new ArrayList<>();
    private final List<KunjunganData> kunjunganList = new ArrayList<>();
    private final List<PinjamData> pinjamList = new ArrayList<>();
    private final List<LogAktivitas> logList = new ArrayList<>();

    private int seqUser = 1;
    private int seqLokasi = 1;
    private int seqBuku = 1;
    private int seqKunjungan = 1;
    private int seqPinjam = 1;
    private int seqLog = 1;

    public MockPerpusService() {
        isiDataAwal();
    }

    private void isiDataAwal() {
        LocalDate hariIni = LocalDate.now();
        LocalDateTime sekarang = LocalDateTime.now();

        // Users (Admin, Petugas, Anggota)
        users.add(new UserData(seqUser++, "Administrator", "admin", HASH_ADMIN, "admin",
                false, sekarang.minusHours(3), "-", "0811-1000-001", "Kantor Perpus Daerah", hariIni.minusMonths(6)));
        users.add(new UserData(seqUser++, "Siti Rahma", "siti", HASH_SITI, "petugas",
                false, sekarang.minusDays(1), "-", "0812-2000-002", "Unit Keliling 1", hariIni.minusMonths(5)));
        users.add(new UserData(seqUser++, "Budi Santoso", "budi", HASH_BUDI, "petugas",
                true, null, "-", "0813-3000-003", "Unit Keliling 1", hariIni.minusMonths(2)));

        users.add(new UserData(seqUser++, "Andi Pratama", "andi_p", HASH_ANGGOTA, "anggota",
                false, null, "Balai Desa Sukamaju", "0852-1111-2201", "RT 02 RW 01 Sukamaju", hariIni.minusDays(28)));
        users.add(new UserData(seqUser++, "Dewi Lestari", "dewi_l", HASH_ANGGOTA, "anggota",
                false, null, "Posyandu Melati", "0852-1111-2202", "Dusun Mekar RT 04", hariIni.minusDays(21)));
        users.add(new UserData(seqUser++, "Rizky Ramadhan", "rizky_r", HASH_ANGGOTA, "anggota",
                false, null, "SDN 2 Mekarsari", "0852-1111-2203", "Jl. Pendidikan No. 12", hariIni.minusDays(18)));
        users.add(new UserData(seqUser++, "Agus Setiawan", "agus_s", HASH_ANGGOTA, "anggota",
                false, null, "Masjid Al-Ikhlas", "0852-1111-2204", "Kp. Cikahuripan Kidul", hariIni.minusDays(10)));
        users.add(new UserData(seqUser++, "Nurul Hidayah", "nurul_h", HASH_ANGGOTA, "anggota",
                false, null, "Taman Baca Pesisir", "0852-1111-2205", "Pantai Indah Blok B", hariIni.minusDays(7)));

        // Lokasi sesuai SQL 2 PDF
        lokasiList.add(new LokasiData(seqLokasi++, "Balai Desa Sukamaju", "Sukamaju", "Cibeber", "Pak Darto (0812-8801-101)"));
        lokasiList.add(new LokasiData(seqLokasi++, "SDN 2 Mekarsari", "Mekarsari", "Cibeber", "Bu Lina (0812-8801-102)"));
        lokasiList.add(new LokasiData(seqLokasi++, "Posyandu Melati", "Karangsari", "Sukaresmi", "Bu Ani (0812-8801-103)"));
        lokasiList.add(new LokasiData(seqLokasi++, "Masjid Al-Ikhlas", "Cikahuripan", "Sukaresmi", "Pak Udin (0812-8801-104)"));
        lokasiList.add(new LokasiData(seqLokasi++, "Taman Baca Pesisir", "Pantai Indah", "Pesisir Timur", "Kang Asep (0812-8801-105)"));

        // Koleksi Buku
        bukuList.add(new BukuData(seqBuku++, "BK001", "Basis Data dan MySQL", "Abdul Kadir", 2022, 4));
        bukuList.add(new BukuData(seqBuku++, "BK002", "Pemrograman Java untuk Pemula", "Eko Kurniawan", 2023, 5));
        bukuList.add(new BukuData(seqBuku++, "BK003", "Desain Antarmuka Pengguna", "Siti Fatimah", 2021, 3));
        bukuList.add(new BukuData(seqBuku++, "BK004", "Budidaya Hidroponik Rumahan", "Hendra Wijaya", 2022, 6));
        bukuList.add(new BukuData(seqBuku++, "BK005", "Dasar Pemrograman JavaFX", "Budi Raharjo", 2024, 6));
        bukuList.add(new BukuData(seqBuku++, "BK006", "Dongeng Nusantara Pilihan", "Laila Sari", 2020, 5));
        bukuList.add(new BukuData(seqBuku++, "BK007", "Panduan Gizi Keluarga Sehat", "dr. Ratna Dewi", 2023, 4));
        bukuList.add(new BukuData(seqBuku++, "BK008", "Wirausaha UMKM Desa Digital", "Dian Permana", 2024, 3));

        // Jadwal Kunjungan (past, today, upcoming)
        kunjunganList.add(new KunjunganData(seqKunjungan++, 1, hariIni.minusDays(17), 2, "SELESAI"));
        kunjunganList.add(new KunjunganData(seqKunjungan++, 2, hariIni.minusDays(12), 3, "SELESAI"));
        kunjunganList.add(new KunjunganData(seqKunjungan++, 3, hariIni.minusDays(8), 2, "SELESAI"));
        kunjunganList.add(new KunjunganData(seqKunjungan++, 4, hariIni.minusDays(4), 3, "SELESAI"));
        kunjunganList.add(new KunjunganData(seqKunjungan++, 1, hariIni, 2, "TERJADWAL"));
        kunjunganList.add(new KunjunganData(seqKunjungan++, 3, hariIni.plusDays(3), 3, "TERJADWAL"));
        kunjunganList.add(new KunjunganData(seqKunjungan++, 4, hariIni.plusDays(7), 2, "TERJADWAL"));
        kunjunganList.add(new KunjunganData(seqKunjungan++, 5, hariIni.plusDays(10), 3, "TERJADWAL"));

        // Peminjaman aktif (termasuk 1 terlambat agar efek denda & highlight merah langsung tampak)
        pinjamList.add(new PinjamData(seqPinjam++, 1, 5, 1,
                hariIni.minusDays(17), hariIni.minusDays(3), null, "DIPINJAM", 0L));
        pinjamList.add(new PinjamData(seqPinjam++, 2, 7, 3,
                hariIni.minusDays(8), hariIni.plusDays(6), null, "DIPINJAM", 0L));
        pinjamList.add(new PinjamData(seqPinjam++, 3, 4, 4,
                hariIni.minusDays(4), hariIni.plusDays(10), null, "DIPINJAM", 0L));

        // Peminjaman sudah kembali pada bulan berjalan (untuk Laporan & Laporan per Lokasi)
        LocalDate awalBulan = hariIni.withDayOfMonth(1);
        pinjamList.add(new PinjamData(seqPinjam++, 4, 4, 1,
                awalBulan, awalBulan.plusDays(14), awalBulan.plusDays(10), "KEMBALI", 0L));
        pinjamList.add(new PinjamData(seqPinjam++, 6, 6, 2,
                awalBulan.plusDays(1), awalBulan.plusDays(15), awalBulan.plusDays(16), "KEMBALI", 500L));
        pinjamList.add(new PinjamData(seqPinjam++, 7, 5, 3,
                awalBulan.plusDays(2), awalBulan.plusDays(16), awalBulan.plusDays(12), "KEMBALI", 0L));
        pinjamList.add(new PinjamData(seqPinjam++, 8, 7, 4,
                awalBulan.plusDays(2), awalBulan.plusDays(16), awalBulan.plusDays(14), "KEMBALI", 0L));

        // Log aktivitas awal
        logList.add(new LogAktivitas(seqLog++, sekarang.minusDays(2).withHour(8).withMinute(15),
                "Administrator (admin)", "LOGIN", "Berhasil masuk"));
        logList.add(new LogAktivitas(seqLog++, sekarang.minusDays(2).withHour(8).withMinute(25),
                "Administrator (admin)", "TAMBAH_LOKASI", "Taman Baca Pesisir - Pantai Indah"));
        logList.add(new LogAktivitas(seqLog++, sekarang.minusDays(1).withHour(9).withMinute(5),
                "Siti Rahma (siti)", "LOGIN", "Berhasil masuk"));
        logList.add(new LogAktivitas(seqLog++, sekarang.minusDays(1).withHour(9).withMinute(18),
                "Siti Rahma (siti)", "TAMBAH_JADWAL", "Balai Desa Sukamaju - Sukamaju " + TanggalUtil.singkat(hariIni)));
        logList.add(new LogAktivitas(seqLog++, sekarang.minusHours(5),
                "Siti Rahma (siti)", "KEMBALI", "Dongeng Nusantara Pilihan dari Rizky Ramadhan (Denda: Rp500)"));
        logList.add(new LogAktivitas(seqLog++, sekarang.minusHours(3),
                "Anonim", "LOGIN_GAGAL", "Username tidak dikenal: tamu"));
    }

    private UserData cariUserById(int idUser) {
        return users.stream().filter(u -> u.idUser == idUser).findFirst().orElse(null);
    }

    private LokasiData cariLokasiById(int idLokasi) {
        return lokasiList.stream().filter(l -> l.idLokasi == idLokasi).findFirst().orElse(null);
    }

    private BukuData cariBukuById(int idBuku) {
        return bukuList.stream().filter(b -> b.idBuku == idBuku).findFirst().orElse(null);
    }

    private KunjunganData cariKunjunganById(int idKunjungan) {
        return kunjunganList.stream().filter(k -> k.idKunjungan == idKunjungan).findFirst().orElse(null);
    }

    private boolean cocok(String target, String keyword) {
        if (keyword == null || keyword.isBlank()) return true;
        if (target == null) return false;
        return target.toLowerCase(Locale.ROOT).contains(keyword.trim().toLowerCase(Locale.ROOT));
    }

    @Override
    public synchronized Akun cariAkun(String username) {
        for (UserData u : users) {
            if (u.username.equalsIgnoreCase(username)) {
                boolean terkunci = u.terkunciSampai != null && u.terkunciSampai.isAfter(LocalDateTime.now());
                String jamBuka = terkunci ? u.terkunciSampai.format(JAM_FORMAT) : null;
                return new Akun(u.idUser, u.namaLengkap, u.username, u.role,
                        u.hashPassword, u.wajibGantiPw, u.gagalLogin, terkunci, jamBuka);
            }
        }
        return null;
    }

    @Override
    public synchronized boolean catatGagal(int idUser, int gagalSebelumnya) {
        UserData u = cariUserById(idUser);
        if (u == null) return false;
        int gagal = gagalSebelumnya + 1;
        boolean kunci = gagal >= AuthDAO.BATAS_GAGAL;
        if (kunci) {
            u.gagalLogin = 0;
            u.terkunciSampai = LocalDateTime.now().plusMinutes(AuthDAO.MENIT_KUNCI);
        } else {
            u.gagalLogin = gagal;
        }
        return kunci;
    }

    @Override
    public synchronized void catatBerhasil(int idUser) {
        UserData u = cariUserById(idUser);
        if (u != null) {
            u.gagalLogin = 0;
            u.terkunciSampai = null;
            u.loginTerakhir = LocalDateTime.now();
        }
    }

    @Override
    public synchronized String ambilHash(int idUser) {
        UserData u = cariUserById(idUser);
        return u == null ? null : u.hashPassword;
    }

    @Override
    public synchronized void simpanPasswordBaru(int idUser, String hashBaru) {
        UserData u = cariUserById(idUser);
        if (u != null) {
            u.hashPassword = hashBaru;
            u.wajibGantiPw = false;
        }
    }

    @Override
    public synchronized void catatLog(Integer idUser, String aksi, String keterangan) {
        String userTampil = "Anonim";
        if (idUser != null) {
            UserData u = cariUserById(idUser);
            if (u != null) {
                userTampil = u.namaLengkap + " (" + u.username + ")";
            }
        }
        logList.add(0, new LogAktivitas(seqLog++, LocalDateTime.now(), userTampil, aksi,
                keterangan == null ? "-" : keterangan));
    }

    @Override
    public synchronized List<LogAktivitas> daftarLog(LocalDate dari, LocalDate sampai,
                                                     String aksiFilter, String keyword) {
        return logList.stream()
                .filter(l -> dari == null || !l.waktu().toLocalDate().isBefore(dari))
                .filter(l -> sampai == null || !l.waktu().toLocalDate().isAfter(sampai))
                .filter(l -> aksiFilter == null || aksiFilter.isBlank()
                        || "Semua".equalsIgnoreCase(aksiFilter)
                        || aksiFilter.equalsIgnoreCase(l.aksi()))
                .filter(l -> cocok(l.userTampil(), keyword)
                        || cocok(l.aksi(), keyword)
                        || cocok(l.keterangan(), keyword))
                .sorted(Comparator.comparing(LogAktivitas::waktu).reversed()
                        .thenComparing(LogAktivitas::idLog, Comparator.reverseOrder()))
                .toList();
    }

    @Override
    public synchronized List<String> daftarAksiLog() {
        return logList.stream().map(LogAktivitas::aksi).distinct().sorted().toList();
    }

    @Override
    public synchronized Ringkasan ambilRingkasan() {
        LocalDate hariIni = LocalDate.now();
        int judul = bukuList.size();
        int stok = bukuList.stream().mapToInt(b -> b.stok).sum();
        int dipinjam = (int) pinjamList.stream().filter(p -> "DIPINJAM".equals(p.status)).count();
        int terlambat = (int) pinjamList.stream()
                .filter(p -> "DIPINJAM".equals(p.status) && p.jatuhTempo.isBefore(hariIni))
                .count();

        List<String> lokasiHariIni = kunjunganList.stream()
                .filter(k -> "TERJADWAL".equals(k.status) && k.tanggal.equals(hariIni))
                .map(k -> cariLokasiById(k.idLokasi))
                .filter(Objects::nonNull)
                .map(l -> l.namaLokasi)
                .toList();
        String teksHariIni = lokasiHariIni.isEmpty() ? "Tidak ada" : String.join(", ", lokasiHariIni);

        String teksBerikut = kunjunganList.stream()
                .filter(k -> "TERJADWAL".equals(k.status) && k.tanggal.isAfter(hariIni))
                .sorted(Comparator.comparing(k -> k.tanggal))
                .findFirst()
                .map(k -> {
                    LokasiData l = cariLokasiById(k.idLokasi);
                    String nama = l == null ? "-" : l.namaLokasi;
                    return nama + " (" + TanggalUtil.panjang(k.tanggal) + ")";
                })
                .orElse("Belum dijadwalkan");

        return new Ringkasan(judul, stok, dipinjam, terlambat, teksHariIni, teksBerikut);
    }

    @Override
    public synchronized List<Buku> semuaBuku(String keyword) {
        return bukuList.stream()
                .filter(b -> cocok(b.kodeBuku, keyword)
                        || cocok(b.judul, keyword)
                        || cocok(b.pengarang, keyword))
                .sorted(Comparator.comparing(b -> b.judul))
                .map(b -> new Buku(b.idBuku, b.kodeBuku, b.judul, b.pengarang, b.tahunTerbit, b.stok))
                .toList();
    }

    @Override
    public synchronized boolean kodeBukuSudahAda(String kodeBuku, Integer excludeId) {
        return bukuList.stream().anyMatch(b -> b.kodeBuku.equalsIgnoreCase(kodeBuku.trim())
                && (excludeId == null || b.idBuku != excludeId));
    }

    @Override
    public synchronized void tambahBuku(String kodeBuku, String judul, String pengarang, int tahunTerbit, int stok) {
        bukuList.add(new BukuData(seqBuku++, kodeBuku.trim(), judul.trim(), pengarang.trim(), tahunTerbit, stok));
    }

    @Override
    public synchronized void ubahBuku(int idBuku, String kodeBuku, String judul, String pengarang,
                                      int tahunTerbit, int stok) {
        BukuData b = cariBukuById(idBuku);
        if (b != null) {
            b.kodeBuku = kodeBuku.trim();
            b.judul = judul.trim();
            b.pengarang = pengarang.trim();
            b.tahunTerbit = tahunTerbit;
            b.stok = stok;
        }
    }

    @Override
    public synchronized boolean hapusBuku(int idBuku) {
        boolean sedangDipinjam = pinjamList.stream()
                .anyMatch(p -> p.idBuku == idBuku && "DIPINJAM".equals(p.status));
        if (sedangDipinjam) return false;
        return bukuList.removeIf(b -> b.idBuku == idBuku);
    }

    @Override
    public synchronized List<Lokasi> semuaLokasi(String keyword) {
        return lokasiList.stream()
                .filter(l -> cocok(l.namaLokasi, keyword)
                        || cocok(l.desa, keyword)
                        || cocok(l.kecamatan, keyword)
                        || cocok(l.kontak, keyword))
                .sorted(Comparator.comparing(l -> l.namaLokasi))
                .map(l -> new Lokasi(l.idLokasi, l.namaLokasi, l.desa, l.kecamatan, l.kontak))
                .toList();
    }

    @Override
    public synchronized boolean namaLokasiSudahAda(String namaLokasi, Integer excludeId) {
        return lokasiList.stream().anyMatch(l -> l.namaLokasi.equalsIgnoreCase(namaLokasi.trim())
                && (excludeId == null || l.idLokasi != excludeId));
    }

    @Override
    public synchronized void tambahLokasi(String namaLokasi, String desa, String kecamatan, String kontak) {
        lokasiList.add(new LokasiData(seqLokasi++, namaLokasi.trim(), desa.trim(), kecamatan.trim(),
                kontak == null ? "" : kontak.trim()));
    }

    @Override
    public synchronized void ubahLokasi(int idLokasi, String namaLokasi, String desa,
                                        String kecamatan, String kontak) {
        LokasiData l = cariLokasiById(idLokasi);
        if (l != null) {
            l.namaLokasi = namaLokasi.trim();
            l.desa = desa.trim();
            l.kecamatan = kecamatan.trim();
            l.kontak = kontak == null ? "" : kontak.trim();
        }
    }

    @Override
    public synchronized boolean hapusLokasi(int idLokasi) {
        boolean dipakaiKunjungan = kunjunganList.stream().anyMatch(k -> k.idLokasi == idLokasi);
        if (dipakaiKunjungan) return false;
        return lokasiList.removeIf(l -> l.idLokasi == idLokasi);
    }

    @Override
    public synchronized List<User> semuaUser(String keyword, String roleFilter) {
        LocalDateTime sekarang = LocalDateTime.now();
        return users.stream()
                .filter(u -> roleFilter == null || roleFilter.isBlank()
                        || "Semua".equalsIgnoreCase(roleFilter)
                        || roleFilter.equalsIgnoreCase(u.role))
                .filter(u -> cocok(u.namaLengkap, keyword) || cocok(u.username, keyword))
                .sorted(Comparator.comparing((UserData u) -> roleUrutan(u.role))
                        .thenComparing(u -> u.namaLengkap))
                .map(u -> new User(
                        u.idUser, u.namaLengkap, u.username, u.role, u.wajibGantiPw,
                        u.terkunciSampai != null && u.terkunciSampai.isAfter(sekarang),
                        u.loginTerakhir))
                .toList();
    }

    private int roleUrutan(String role) {
        return switch (role) {
            case "admin" -> 0;
            case "petugas" -> 1;
            default -> 2;
        };
    }

    @Override
    public synchronized boolean usernameSudahAda(String username, Integer excludeId) {
        return users.stream().anyMatch(u -> u.username.equalsIgnoreCase(username.trim())
                && (excludeId == null || u.idUser != excludeId));
    }

    @Override
    public synchronized String tambahUser(String namaLengkap, String username, String role) {
        String sementara = PasswordUtil.buatSementara();
        users.add(new UserData(seqUser++, namaLengkap.trim(), username.trim(),
                PasswordUtil.hash(sementara), role, true, null,
                "-", "-", "-", LocalDate.now()));
        return sementara;
    }

    @Override
    public synchronized void ubahUser(int idUser, String namaLengkap, String username, String role) {
        UserData u = cariUserById(idUser);
        if (u != null) {
            u.namaLengkap = namaLengkap.trim();
            u.username = username.trim();
            u.role = role;
        }
    }

    @Override
    public synchronized boolean hapusUser(int idUser) {
        boolean adaPinjam = pinjamList.stream().anyMatch(p -> p.idUser == idUser);
        boolean adaKunjungan = kunjunganList.stream().anyMatch(k -> k.idPetugas == idUser);
        if (adaPinjam || adaKunjungan) return false;
        return users.removeIf(u -> u.idUser == idUser);
    }

    @Override
    public synchronized String resetPasswordUser(int idUser) {
        UserData u = cariUserById(idUser);
        if (u == null) return null;
        String sementara = PasswordUtil.buatSementara();
        u.hashPassword = PasswordUtil.hash(sementara);
        u.wajibGantiPw = true;
        u.gagalLogin = 0;
        u.terkunciSampai = null;
        return sementara;
    }

    @Override
    public synchronized List<Anggota> semuaAnggota(String keyword, String lokasiFilter) {
        return users.stream()
                .filter(u -> "anggota".equals(u.role))
                .filter(u -> lokasiFilter == null || lokasiFilter.isBlank()
                        || "Semua Lokasi".equalsIgnoreCase(lokasiFilter)
                        || lokasiFilter.equalsIgnoreCase(u.lokasiDaftar))
                .filter(u -> cocok(u.namaLengkap, keyword)
                        || cocok(u.username, keyword)
                        || cocok(u.lokasiDaftar, keyword)
                        || cocok(u.kontak, keyword))
                .sorted(Comparator.comparing(u -> u.namaLengkap))
                .map(u -> new Anggota(
                        u.idUser, u.namaLengkap, u.username,
                        u.lokasiDaftar == null ? "-" : u.lokasiDaftar,
                        u.kontak == null ? "-" : u.kontak,
                        u.alamat == null ? "-" : u.alamat,
                        jumlahPinjamanAktif(u.idUser),
                        u.tanggalDaftar != null ? u.tanggalDaftar : LocalDate.now()))
                .toList();
    }

    @Override
    public synchronized String daftarAnggotaBaru(String namaLengkap, String username,
                                                 String lokasiDaftar, String kontak, String alamat) {
        String sementara = PasswordUtil.buatSementara();
        users.add(new UserData(seqUser++, namaLengkap.trim(), username.trim(),
                PasswordUtil.hash(sementara), "anggota", true, null,
                lokasiDaftar, kontak, alamat, LocalDate.now()));
        return sementara;
    }

    @Override
    public synchronized void ubahAnggota(int idUser, String namaLengkap, String username,
                                         String lokasiDaftar, String kontak, String alamat) {
        UserData u = cariUserById(idUser);
        if (u != null && "anggota".equals(u.role)) {
            u.namaLengkap = namaLengkap.trim();
            u.username = username.trim();
            u.lokasiDaftar = lokasiDaftar;
            u.kontak = kontak;
            u.alamat = alamat;
        }
    }

    @Override
    public synchronized boolean hapusAnggota(int idUser) {
        boolean adaPinjam = pinjamList.stream().anyMatch(p -> p.idUser == idUser);
        if (adaPinjam) return false;
        return users.removeIf(u -> u.idUser == idUser && "anggota".equals(u.role));
    }

    @Override
    public synchronized List<Pilihan> daftarLokasiPilihan() {
        return lokasiList.stream()
                .sorted(Comparator.comparing(l -> l.namaLokasi))
                .map(l -> new Pilihan(l.idLokasi, l.namaLokasi + " - " + l.desa))
                .toList();
    }

    @Override
    public synchronized List<Kunjungan> semuaKunjungan(String statusFilter) {
        return kunjunganList.stream()
                .filter(k -> statusFilter == null || statusFilter.isBlank()
                        || "Semua".equalsIgnoreCase(statusFilter)
                        || statusFilter.equalsIgnoreCase(k.status))
                .sorted(Comparator.comparing((KunjunganData k) -> k.tanggal).reversed())
                .map(k -> {
                    LokasiData l = cariLokasiById(k.idLokasi);
                    UserData p = cariUserById(k.idPetugas);
                    return new Kunjungan(
                            k.idKunjungan,
                            k.tanggal,
                            l == null ? "-" : l.namaLokasi,
                            l == null ? "-" : l.desa,
                            p == null ? "-" : p.namaLengkap,
                            k.status
                    );
                })
                .toList();
    }

    @Override
    public synchronized boolean kunjunganSudahAda(int idLokasi, LocalDate tanggal) {
        return kunjunganList.stream().anyMatch(k -> k.idLokasi == idLokasi && k.tanggal.equals(tanggal));
    }

    @Override
    public synchronized void tambahKunjungan(int idLokasi, LocalDate tanggal, int idPetugas) {
        kunjunganList.add(new KunjunganData(seqKunjungan++, idLokasi, tanggal, idPetugas, "TERJADWAL"));
    }

    @Override
    public synchronized boolean ubahStatusKunjungan(int idKunjungan, String statusBaru) {
        KunjunganData k = cariKunjunganById(idKunjungan);
        if (k == null || !"TERJADWAL".equals(k.status)) return false;
        k.status = statusBaru;
        return true;
    }

    @Override
    public synchronized List<Pilihan> daftarKunjunganAktif() {
        LocalDate hariIni = LocalDate.now();
        return kunjunganList.stream()
                .filter(k -> "TERJADWAL".equals(k.status) && !k.tanggal.isAfter(hariIni))
                .sorted(Comparator.comparing((KunjunganData k) -> k.tanggal).reversed())
                .map(k -> {
                    LokasiData l = cariLokasiById(k.idLokasi);
                    String nama = l == null ? "-" : l.namaLokasi;
                    return new Pilihan(k.idKunjungan, TanggalUtil.singkat(k.tanggal) + " " + nama);
                })
                .toList();
    }

    @Override
    public synchronized List<Pilihan> daftarAnggotaPilihan() {
        return users.stream()
                .filter(u -> "anggota".equals(u.role))
                .sorted(Comparator.comparing(u -> u.namaLengkap))
                .map(u -> new Pilihan(u.idUser, u.namaLengkap + " (" + u.username + ")"))
                .toList();
    }

    @Override
    public synchronized List<Pilihan> daftarBukuTersedia() {
        return bukuList.stream()
                .filter(b -> b.stok > 0)
                .sorted(Comparator.comparing(b -> b.judul))
                .map(b -> new Pilihan(b.idBuku, b.kodeBuku + " - " + b.judul + " (stok " + b.stok + ")"))
                .toList();
    }

    @Override
    public synchronized List<PeminjamanAktif> daftarPeminjamanAktif() {
        return pinjamList.stream()
                .filter(p -> "DIPINJAM".equals(p.status))
                .sorted(Comparator.comparing(p -> p.jatuhTempo))
                .map(p -> {
                    BukuData b = cariBukuById(p.idBuku);
                    UserData u = cariUserById(p.idUser);
                    KunjunganData k = cariKunjunganById(p.idKunjungan);
                    LokasiData l = k == null ? null : cariLokasiById(k.idLokasi);
                    return new PeminjamanAktif(
                            p.idPinjam,
                            p.idBuku,
                            b == null ? "-" : b.judul,
                            u == null ? "-" : u.namaLengkap,
                            l == null ? "-" : l.namaLokasi,
                            p.tglPinjam,
                            p.jatuhTempo
                    );
                })
                .toList();
    }

    @Override
    public synchronized int jumlahPinjamanAktif(int idAnggota) {
        return (int) pinjamList.stream()
                .filter(p -> p.idUser == idAnggota && "DIPINJAM".equals(p.status))
                .count();
    }

    @Override
    public synchronized boolean pinjamBuku(int idKunjungan, int idAnggota, int idBuku) {
        BukuData b = cariBukuById(idBuku);
        KunjunganData k = cariKunjunganById(idKunjungan);
        if (b == null || b.stok <= 0 || k == null) {
            return false;
        }
        b.stok -= 1;
        LocalDate tglPinjam = k.tanggal;
        LocalDate jatuhTempo = tglPinjam.plusDays(PeminjamanDAO.LAMA_PINJAM_HARI);
        pinjamList.add(new PinjamData(seqPinjam++, idBuku, idAnggota, idKunjungan,
                tglPinjam, jatuhTempo, null, "DIPINJAM", 0L));
        return true;
    }

    @Override
    public synchronized long kembalikanBuku(int idPinjam, int idBuku) {
        PinjamData p = pinjamList.stream()
                .filter(item -> item.idPinjam == idPinjam && "DIPINJAM".equals(item.status))
                .findFirst()
                .orElse(null);
        if (p == null) {
            return -1L;
        }
        long hariTerlambat = Math.max(0L, ChronoUnit.DAYS.between(p.jatuhTempo, LocalDate.now()));
        long denda = hariTerlambat * PeminjamanAktif.TARIF_DENDA_PER_HARI;
        p.status = "KEMBALI";
        p.tglKembali = LocalDate.now();
        p.denda = denda;

        BukuData b = cariBukuById(idBuku);
        if (b != null) {
            b.stok += 1;
        }
        return denda;
    }

    @Override
    public synchronized List<LaporanItem> laporanPeminjaman(LocalDate dari, LocalDate sampai,
                                                          String statusFilter, String keyword) {
        LocalDate hariIni = LocalDate.now();
        return pinjamList.stream()
                .filter(p -> dari == null || !p.tglPinjam.isBefore(dari))
                .filter(p -> sampai == null || !p.tglPinjam.isAfter(sampai))
                .filter(p -> {
                    if (statusFilter == null || statusFilter.isBlank() || "Semua".equalsIgnoreCase(statusFilter)) {
                        return true;
                    }
                    if ("TERLAMBAT".equalsIgnoreCase(statusFilter)) {
                        return "DIPINJAM".equals(p.status) && p.jatuhTempo.isBefore(hariIni);
                    }
                    return statusFilter.equalsIgnoreCase(p.status);
                })
                .map(p -> {
                    BukuData b = cariBukuById(p.idBuku);
                    UserData u = cariUserById(p.idUser);
                    KunjunganData k = cariKunjunganById(p.idKunjungan);
                    LokasiData l = k == null ? null : cariLokasiById(k.idLokasi);
                    return new LaporanItem(
                            p.idPinjam,
                            b == null ? "-" : b.judul,
                            u == null ? "-" : u.namaLengkap,
                            l == null ? "-" : l.namaLokasi,
                            p.tglPinjam,
                            p.jatuhTempo,
                            p.tglKembali,
                            p.status,
                            p.denda
                    );
                })
                .filter(item -> cocok(item.judulBuku(), keyword)
                        || cocok(item.peminjam(), keyword)
                        || cocok(item.lokasi(), keyword))
                .sorted(Comparator.comparing(LaporanItem::tglPinjam).reversed()
                        .thenComparing(LaporanItem::idPinjam, Comparator.reverseOrder()))
                .toList();
    }

    @Override
    public synchronized List<LaporanLokasiItem> laporanPerLokasi(int bulan, int tahun) {
        Map<Integer, List<PinjamData>> perLokasi = new LinkedHashMap<>();
        for (PinjamData p : pinjamList) {
            if (p.tglPinjam.getMonthValue() == bulan && p.tglPinjam.getYear() == tahun) {
                KunjunganData k = cariKunjunganById(p.idKunjungan);
                if (k != null) {
                    perLokasi.computeIfAbsent(k.idLokasi, key -> new ArrayList<>()).add(p);
                }
            }
        }

        List<LaporanLokasiItem> hasil = new ArrayList<>();
        for (Map.Entry<Integer, List<PinjamData>> entry : perLokasi.entrySet()) {
            LokasiData l = cariLokasiById(entry.getKey());
            if (l == null) continue;
            List<PinjamData> list = entry.getValue();
            int kunjunganUnik = (int) list.stream().map(p -> p.idKunjungan).distinct().count();
            int dipinjam = (int) list.stream().filter(p -> "DIPINJAM".equals(p.status)).count();
            int kembali = (int) list.stream().filter(p -> "KEMBALI".equals(p.status)).count();
            long denda = list.stream().mapToLong(p -> p.denda).sum();
            hasil.add(new LaporanLokasiItem(l.namaLokasi, l.desa, l.kecamatan,
                    kunjunganUnik, list.size(), dipinjam, kembali, denda));
        }
        hasil.sort(Comparator.comparingInt(LaporanLokasiItem::jumlahPeminjaman).reversed()
                .thenComparing(LaporanLokasiItem::namaLokasi));
        return hasil;
    }
}
