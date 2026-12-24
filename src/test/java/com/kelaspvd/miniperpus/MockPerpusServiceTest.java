package com.kelaspvd.miniperpus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.kelaspvd.miniperpus.model.Akun;
import com.kelaspvd.miniperpus.model.Anggota;
import com.kelaspvd.miniperpus.model.Buku;
import com.kelaspvd.miniperpus.model.LaporanItem;
import com.kelaspvd.miniperpus.model.LaporanLokasiItem;
import com.kelaspvd.miniperpus.model.LogAktivitas;
import com.kelaspvd.miniperpus.model.Lokasi;
import com.kelaspvd.miniperpus.model.PeminjamanAktif;
import com.kelaspvd.miniperpus.model.Ringkasan;
import com.kelaspvd.miniperpus.model.User;
import com.kelaspvd.miniperpus.service.MockPerpusService;
import com.kelaspvd.miniperpus.util.PasswordUtil;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MockPerpusServiceTest {

    private MockPerpusService service;

    @BeforeEach
    void setUp() {
        service = new MockPerpusService();
    }

    @Test
    void loginDanPenguncianAkunTigaKaliSalah() {
        Akun admin = service.cariAkun("admin");
        assertNotNull(admin);
        assertFalse(admin.terkunci());

        assertFalse(service.catatGagal(admin.idUser(), 0));
        assertFalse(service.catatGagal(admin.idUser(), 1));
        assertTrue(service.catatGagal(admin.idUser(), 2));

        Akun terkunci = service.cariAkun("admin");
        assertTrue(terkunci.terkunci());
        assertNotNull(terkunci.jamBuka());
    }

    @Test
    void resetPasswordMengisiWajibGantiPwDanMembukaKunci() {
        Akun siti = service.cariAkun("siti");
        assertNotNull(siti);
        assertFalse(siti.wajibGanti());

        String sementara = service.resetPasswordUser(siti.idUser());
        assertNotNull(sementara);
        assertEquals(8, sementara.length());

        Akun setelahReset = service.cariAkun("siti");
        assertTrue(setelahReset.wajibGanti());
        assertTrue(PasswordUtil.cocok(sementara, setelahReset.hashPassword()));

        List<User> list = service.semuaUser("siti", "petugas");
        assertEquals(1, list.size());
        assertTrue(list.get(0).wajibGantiPw());
    }

    @Test
    void crudLokasiDanCegahHapusJikaDipakaiKunjungan() {
        int awal = service.semuaLokasi(null).size();
        service.tambahLokasi("Balai RW 05", "Cibarusah", "Cibarusah", "Pak RT");
        assertEquals(awal + 1, service.semuaLokasi(null).size());
        assertTrue(service.namaLokasiSudahAda("Balai RW 05", null));

        Lokasi baru = service.semuaLokasi("Balai RW 05").get(0);
        service.ubahLokasi(baru.idLokasi(), "Balai RW 06", "Cibarusah Jaya", "Cibarusah", "Bu RW");
        assertTrue(service.namaLokasiSudahAda("Balai RW 06", null));
        assertTrue(service.hapusLokasi(baru.idLokasi()));

        // Lokasi pertama (Balai Desa Sukamaju) sudah dipakai jadwal kunjungan
        Lokasi terpakai = service.semuaLokasi("Balai Desa Sukamaju").get(0);
        assertFalse(service.hapusLokasi(terpakai.idLokasi()));
    }

    @Test
    void pendaftaranAnggotaBaruMunculDiDaftarDanPeminjaman() {
        String kode = service.daftarAnggotaBaru("Sari Indah", "sari_i",
                "Balai Desa Sukamaju", "0812-9999", "RT 01");
        assertNotNull(kode);

        List<Anggota> daftar = service.semuaAnggota("sari_i", "Balai Desa Sukamaju");
        assertEquals(1, daftar.size());
        assertEquals("Sari Indah", daftar.get(0).namaLengkap());
        assertTrue(service.daftarAnggotaPilihan().stream().anyMatch(p -> p.teks().contains("Sari Indah")));
    }

    @Test
    void peminjamanDanPengembalianMenghitungDenda500PerHari() {
        List<PeminjamanAktif> aktif = service.daftarPeminjamanAktif();
        PeminjamanAktif terlambat = aktif.stream()
                .filter(p -> p.sisaHari() < 0)
                .findFirst()
                .orElseThrow();

        long expectedDenda = terlambat.hariTerlambat() * 500L;
        assertTrue(expectedDenda > 0);

        Buku sebelum = service.semuaBuku(null).stream()
                .filter(b -> b.idBuku() == terlambat.idBuku())
                .findFirst()
                .orElseThrow();

        long dendaTersimpan = service.kembalikanBuku(terlambat.idPinjam(), terlambat.idBuku());
        assertEquals(expectedDenda, dendaTersimpan);

        Buku sesudah = service.semuaBuku(null).stream()
                .filter(b -> b.idBuku() == terlambat.idBuku())
                .findFirst()
                .orElseThrow();
        assertEquals(sebelum.stok() + 1, sesudah.stok());

        List<LaporanItem> laporan = service.laporanPeminjaman(null, null, "KEMBALI", null);
        assertTrue(laporan.stream().anyMatch(i -> i.idPinjam() == terlambat.idPinjam() && i.denda() == expectedDenda));
    }

    @Test
    void ringkasanLaporanLokasiDanFilterLogBerfungsi() {
        Ringkasan r = service.ambilRingkasan();
        assertTrue(r.judulBuku() > 0);
        assertTrue(r.stokTersedia() > 0);

        LocalDate kini = LocalDate.now();
        List<LaporanLokasiItem> perLokasi = service.laporanPerLokasi(kini.getMonthValue(), kini.getYear());
        assertFalse(perLokasi.isEmpty());

        service.catatLog(1, "UJI_LOG", "Catatan uji filter tanggal");
        List<LogAktivitas> logs = service.daftarLog(kini, kini, "UJI_LOG", "filter tanggal");
        assertEquals(1, logs.size());
    }
}
