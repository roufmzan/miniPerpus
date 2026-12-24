package com.kelaspvd.miniperpus.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utilitas pemformatan tanggal dan waktu berbahasa Indonesia agar konsisten di semua OS.
 */
public class TanggalUtil {

    private static final String[] HARI = {
            "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
    };
    private static final String[] BULAN = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };
    private static final DateTimeFormatter SINGKAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter WAKTU_SINGKAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public static String panjang(LocalDate t) {
        if (t == null) return "-";
        return HARI[t.getDayOfWeek().getValue() - 1] + ", " + t.getDayOfMonth()
                + " " + BULAN[t.getMonthValue() - 1] + " " + t.getYear();
    }

    public static String singkat(LocalDate t) {
        return t == null ? "-" : t.format(SINGKAT);
    }

    public static String waktuSingkat(LocalDateTime dt) {
        return dt == null ? "-" : dt.format(WAKTU_SINGKAT);
    }

    public static String namaBulan(int bulan) {
        if (bulan < 1 || bulan > 12) return "-";
        return BULAN[bulan - 1];
    }
}
