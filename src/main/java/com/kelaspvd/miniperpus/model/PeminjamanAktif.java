package com.kelaspvd.miniperpus.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Satu transaksi buku yang sedang dipinjam (belum dikembalikan), beserta perhitungan denda Rp500/hari.
 */
public record PeminjamanAktif(
        int idPinjam,
        int idBuku,
        String judul,
        String peminjam,
        String lokasi,
        LocalDate tglPinjam,
        LocalDate jatuhTempo
) {
    public static final long TARIF_DENDA_PER_HARI = 500L;

    /**
     * Selisih hari dari hari ini ke jatuh tempo (nilai negatif berarti terlambat).
     */
    public long sisaHari() {
        return ChronoUnit.DAYS.between(LocalDate.now(), jatuhTempo);
    }

    /**
     * Jumlah hari keterlambatan (0 jika belum jatuh tempo).
     */
    public long hariTerlambat() {
        long sisa = sisaHari();
        return sisa < 0 ? -sisa : 0;
    }

    /**
     * Total denda keterlambatan sebesar Rp500 per hari (Tugas 15 No. 4).
     */
    public long denda() {
        return hariTerlambat() * TARIF_DENDA_PER_HARI;
    }

    public String keterangan() {
        long sisa = sisaHari();
        if (sisa < 0) return "TERLAMBAT " + (-sisa) + " hari";
        if (sisa == 0) return "Jatuh tempo hari ini";
        return "Sisa " + sisa + " hari";
    }
}
