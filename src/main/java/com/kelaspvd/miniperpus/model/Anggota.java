package com.kelaspvd.miniperpus.model;

import java.time.LocalDate;

/**
 * Data warga dengan role anggota untuk pendaftaran anggota baru di lokasi (Tugas 15 No. 7).
 */
public record Anggota(
        int idUser,
        String namaLengkap,
        String username,
        String lokasiDaftar,
        String kontak,
        String alamat,
        int pinjamanAktif,
        LocalDate tanggalDaftar
) {
}
