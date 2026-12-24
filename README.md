# Mini Perpustakaan Keliling (`miniPerpus`)

Aplikasi desktop **Mini Perpustakaan Keliling Daerah** berbasis **Java 21**, **JavaFX 21**, dan **MySQL** untuk operasional mobil perpustakaan keliling (admin kepala perpustakaan, petugas lapangan di mobil, serta pengelolaan data warga/anggota).

Proyek ini dibuat untuk tugas kelompok **Pemrograman Visual (Desktop)** (Pertemuan 11–15 / Tugas 15) dengan arsitektur frontend yang sudah lengkap, dapat dijalankan langsung tanpa database menggunakan **Mode Simulasi**, serta sudah disiapkan lapisan **DAO & JDBC** agar tim backend dapat langsung menghubungkannya ke database MySQL `pvd_miniperpus`.

---

## Daftar Fitur yang Tersedia

### 1. Modul Dasar & Keamanan (Pertemuan 11–14)
- **Login Aman & Penguncian Akun**: Verifikasi hash password **BCrypt** (`PasswordUtil`), pesan error umum agar tidak membocorkan username, kunci akun sementara **5 menit** setelah 3 kali salah password, serta penolakan login untuk akun ber-role `anggota`.
- **Wajib Ganti Password**: Pengguna baru atau pengguna yang di-reset password-nya (`wajib_ganti_pw = 1`) dipaksa mengganti password saat login pertama dengan aturan password kuat (`Validator.passwordKuat`: 8–50 karakter, tanpa spasi, wajib ada huruf dan angka).
- **Hak Akses Berbasis Role (`Sesi`)**: Membedakan tampilan dan akses antara `admin` dan `petugas` secara berlapis (menyembunyikan menu/sidebar di `DashboardView` sekaligus memvalidasi ulang di controller).
- **Beranda Ringkasan**: Menampilkan 4 kartu statistik (judul buku, eksemplar tersedia, sedang dipinjam, terlambat kembali), jadwal kunjungan hari ini & berikutnya, serta tombol akses cepat.
- **Data Buku**: Pencarian live dan CRUD lengkap (Tambah, Ubah, Hapus) via dialog modal dengan validasi inline dan proteksi hapus jika buku sedang dipinjam.
- **Jadwal Kunjungan**: Penjadwalan titik singgah mobil perpustakaan (validasi tanggal tidak boleh lewat, satu lokasi maksimal 1 jadwal per tanggal), filter status, serta ubah status `TERJADWAL` → `SELESAI` / `BATAL`.
- **Peminjaman & Pengembalian Transaksional**: Batas maksimal **3 buku per anggota**, jatuh tempo otomatis **+14 hari** dari tanggal kunjungan, penanda merah untuk pinjaman `TERLAMBAT`, serta update stok buku otomatis saat pinjam/kembali.
- **Laporan Peminjaman**: Filter rentang tanggal, status (`DIPINJAM`, `KEMBALI`, `TERLAMBAT`), pencarian teks, **Export CSV**, dan **Cetak**.
- **Pengaturan Koneksi Database**: Form koneksi MySQL berbasis `java.util.prefs.Preferences` sehingga tidak perlu kompilasi ulang saat berpindah laptop/password MySQL.

### 2. Modul Tugas 15 (No. 1–7)
1. **Data Lokasi *(khusus admin)***: Halaman CRUD + pencarian (`LokasiView` & `LokasiFormView`) dengan pola seperti Data Buku, lengkap dengan proteksi hapus jika lokasi sudah dipakai pada jadwal kunjungan.
2. **Log Aktivitas *(khusus admin)***: Tabel riwayat `Waktu`, `User`, `Aksi`, dan `Keterangan` dengan filter rentang tanggal, jenis aksi, pencarian kata kunci, dan Export CSV.
3. **Laporan per Lokasi (Bulanan)**: Rekap jumlah kunjungan, jumlah peminjaman, buku aktif/kembali, dan total denda tiap lokasi/desa per bulan menggunakan `JOIN peminjaman, kunjungan, lokasi` + `GROUP BY`, dilengkapi grafik `BarChart` dan Export CSV.
4. **Denda Keterlambatan Rp500/hari**: Otomatis menghitung keterlambatan (`Rp500 × hari terlambat`), menampilkan estimasi denda di tabel peminjaman aktif dan dialog konfirmasi pengembalian, serta menyimpan nominalnya ke kolom `denda`.
5. **Tombol Reset Password di Data User *(khusus admin)***: Menghasilkan password sementara acak baru, menyimpannya dalam bentuk hash BCrypt, membuka kunci akun jika terkunci, dan mengisi `wajib_ganti_pw = 1`.
6. **Logout Otomatis 10 Menit Tanpa Aktivitas**: Menggunakan `PauseTransition` (`Duration.minutes(10)`) dan `EventFilter` `MouseEvent.ANY` + `KeyEvent.ANY` pada `Scene` di `DashboardController`, lengkap dengan indikator hitung mundur pada status bar.
7. **Halaman Data Anggota Khusus Warga**: Halaman khusus pendaftaran warga (`role = anggota`) di lokasi layanan beserta pencarian, filter lokasi pendaftaran, pemantauan kuota pinjaman aktif (`X / 3`), dan tombol generator username otomatis.

---

## Struktur Proyek

```text
miniPerpus/
├── pom.xml                                  # Konfigurasi Maven, JavaFX 21, MySQL, jBCrypt, Shade, jpackage
└── src/
    ├── main/
    │   ├── java/com/kelaspvd/miniperpus/
    │   │   ├── Launcher.java                # Entry point non-Application (untuk fat JAR / jpackage)
    │   │   ├── MainApp.java                 # Entry point JavaFX, load tema CSS & ikon jendela
    │   │   ├── controller/                  # Seluruh controller UI JavaFX
    │   │   │   ├── LoginController.java
    │   │   │   ├── KoneksiController.java
    │   │   │   ├── GantiPasswordController.java
    │   │   │   ├── DashboardController.java # Shell navigasi, role guard, & auto-logout 10 menit
    │   │   │   ├── BerandaController.java
    │   │   │   ├── BukuController.java & BukuFormController.java
    │   │   │   ├── LokasiController.java & LokasiFormController.java
    │   │   │   ├── UserController.java
    │   │   │   ├── AnggotaController.java & AnggotaFormController.java
    │   │   │   ├── KunjunganController.java
    │   │   │   ├── PeminjamanController.java
    │   │   │   ├── LaporanController.java
    │   │   │   ├── LaporanLokasiController.java
    │   │   │   └── LogAktivitasController.java
    │   │   ├── model/                       # Java records untuk data & tabel UI
    │   │   ├── service/                     # Abstraksi layanan data (Frontend <-> Simulasi / MySQL)
    │   │   │   ├── PerpusService.java       # Kontrak interface seluruh operasi data
    │   │   │   ├── ServiceLocator.java      # Pengatur mode aktif (Simulasi vs MySQL)
    │   │   │   ├── MockPerpusService.java   # Implementasi in-memory lengkap dengan data contoh
    │   │   │   └── JdbcPerpusService.java   # Implementasi JDBC yang memanggil kelas-kelas DAO
    │   │   ├── dao/                         # Query SQL JDBC untuk tiap tabel MySQL
    │   │   ├── database/
    │   │   │   └── DatabaseConnection.java  # Koneksi MySQL + simpan konfigurasi di Preferences
    │   │   └── util/                        # PasswordUtil, Validator, TanggalUtil, FormatUtil, Sesi, AlertHelper, ErrorHandler, MigrasiPassword
    │   └── resources/com/kelaspvd/miniperpus/
    │       ├── ikon.png                     # Ikon jendela aplikasi
    │       ├── styles.css                   # Tema CSS modern aplikasi
    │       └── View/                        # 17 file FXML untuk seluruh halaman & dialog modal
    └── test/java/com/kelaspvd/miniperpus/
        ├── FxmlWiringTest.java              # Uji validasi fx:controller, fx:id, onAction, & styles.css
        ├── MockPerpusServiceTest.java       # Uji alur bisnis simulasi (login, denda, laporan, dll.)
        └── PasswordAndValidatorTest.java    # Uji BCrypt, validator input, & format tanggal/Rupiah
```

---

## Cara Menjalankan Aplikasi

### Prasyarat
- **JDK 21 LTS** terpasang (di IntelliJ: `Project Structure` → `SDK 21`).
- Maven Wrapper (`./mvnw` / `mvnw.cmd`) sudah tersedia di dalam repositori.

### Menjalankan dari IntelliJ IDEA
1. Buka folder proyek `miniPerpus` di IntelliJ IDEA dan tunggu proses sinkronisasi Maven selesai.
2. Jalankan kelas `com.kelaspvd.miniperpus.Launcher` (`Run 'Launcher.main()'`).

### Menjalankan dari Terminal
```bash
# macOS / Linux
./mvnw javafx:run

# Windows
mvnw.cmd javafx:run
```

### Akun Demo (Mode Simulasi)
Secara default, `ServiceLocator` aktif di **Mode Simulasi** agar UI bisa langsung dicoba tanpa MySQL:

| Role | Username | Password | Catatan Pengujian |
| :--- | :--- | :--- | :--- |
| `admin` | `admin` | `admin123` | Akses penuh (termasuk Data Lokasi, Data User, Log Aktivitas) |
| `petugas` | `siti` | `siti123` | Menu admin disembunyikan otomatis |
| `petugas` | `budi` | `budi123` | `wajib_ganti_pw = 1` (memunculkan dialog wajib ganti password saat login) |
| `anggota` | `andi_p` | `anggota123` | Ditolak masuk ke aplikasi petugas |

---

## Panduan Integrasi untuk Tim Backend (MySQL)

Seluruh controller berkomunikasi melalui interface `PerpusService` (`ServiceLocator.get()`), sehingga perubahan dari data simulasi ke database MySQL tidak perlu mengubah kode UI maupun controller.

### 1. Penyiapan Database `pvd_miniperpus`
1. Jalankan **SQL 1** dan **SQL 2** dari modul Pertemuan 15a pada database `pvd_miniperpus`.
2. Tambahkan kolom `denda` pada tabel `peminjaman` untuk mendukung **Tugas 15 No. 4**:
   ```sql
   USE pvd_miniperpus;

   ALTER TABLE peminjaman
       ADD COLUMN denda BIGINT NOT NULL DEFAULT 0 AFTER status;
   ```
3. *(Opsional)* Jika data user lama di tabel `users` masih menyimpan password teks biasa, jalankan kelas utilitas sekali jalan `com.kelaspvd.miniperpus.util.MigrasiPassword` (`Run 'MigrasiPassword.main()'`).
4. *(Disarankan untuk keamanan)* Buat user MySQL khusus dengan hak terbatas (SQL 3 modul 15c):
   ```sql
   CREATE USER IF NOT EXISTS 'perpus_app'@'localhost' IDENTIFIED BY 'Keliling#2026';
   GRANT SELECT, INSERT, UPDATE, DELETE ON pvd_miniperpus.* TO 'perpus_app'@'localhost';
   FLUSH PRIVILEGES;
   ```

### 2. Mengaktifkan Mode MySQL
Ada dua cara:
- **Lewat UI saat aplikasi berjalan**: Di halaman Login, klik **Pengaturan koneksi database**, isi `Host`, `Port`, `User MySQL`, dan `Password MySQL`, lalu klik **Sambungkan**. Aplikasi otomatis beralih ke `JdbcPerpusService`.
- **Sebagai default permanen untuk rilis produksi**: Ubah nilai awal di [ServiceLocator.java](file:///Users/rouf/Documents/miniPerpus/src/main/java/com/kelaspvd/miniperpus/service/ServiceLocator.java) menjadi:
  ```java
  private static boolean modeSimulasi = false;
  ```
  Saat `modeSimulasi = false`, `MainApp.start()` akan otomatis memeriksa koneksi MySQL melalui `KoneksiController.pastikanTerhubung()` sebelum menampilkan halaman Login.

### 3. Catatan Pengembangan Backend Lanjutan
- **`AnggotaDAO`**: Pada tabel `users` standar Pertemuan 14 belum ada kolom khusus `lokasi_daftar`, `kontak`, dan `alamat`, sehingga di `AnggotaDAO` lokasi terakhir diturunkan dari riwayat peminjaman sedangkan kontak/alamat tampil `-`. Jika tim backend menambahkan kolom tersebut di tabel `users` (atau tabel profil anggota terpisah), cukup sesuaikan query di [AnggotaDAO.java](file:///Users/rouf/Documents/miniPerpus/src/main/java/com/kelaspvd/miniperpus/dao/AnggotaDAO.java) dan [JdbcPerpusService.java](file:///Users/rouf/Documents/miniPerpus/src/main/java/com/kelaspvd/miniperpus/service/JdbcPerpusService.java).

---

## Pengujian & Pemaketan Aplikasi (Build)

### Menjalankan Unit Test
```bash
./mvnw test
```
Pengujian mencakup:
- `PasswordAndValidatorTest` — hashing & verifikasi BCrypt, validator input, format tanggal & Rupiah.
- `FxmlWiringTest` — validasi seluruh 17 file FXML, pencocokan `fx:controller`, field `@FXML`, method `onAction`, serta class CSS pada `styles.css`.
- `MockPerpusServiceTest` — skenario kunci akun 3x gagal, reset password (`wajib_ganti_pw = 1`), CRUD lokasi, pendaftaran anggota, perhitungan denda Rp500/hari, laporan bulanan per lokasi, dan filter log aktivitas.

### Membuat Fat JAR (`target/miniPerpus.jar`)
```bash
./mvnw clean package
```

### Membungkus Aplikasi Siap Pakai (`jpackage`)
```bash
./mvnw clean verify
```
Hasil aplikasi berada di `target/aplikasi/MiniPerpus`.
> **Catatan Windows (`MiniPerpus.exe`)**: Untuk memakai ikon aplikasi di Windows, siapkan file `ikon.ico` di folder utama proyek (sejajar `pom.xml`) dan aktifkan argumen `--icon` pada konfigurasi `maven-antrun-plugin` di `pom.xml`. Di macOS/Linux, biarkan baris `--icon` tetap dikomentari karena format `.ico` khusus Windows.

---

## Daftar Kelengkapan Pengumpulan Tugas Proyek
Sesuai panduan Pertemuan 15b:
1. Folder proyek tanpa folder `target/` dan `dist/`.
2. File zip aplikasi hasil `jpackage` (`MiniPerpus`).
3. File ekspor database `.sql` (`pvd_miniperpus`).
4. Laporan singkat (user story, ERD/mockup, tangkapan layar aplikasi, dan hasil uji coba).
