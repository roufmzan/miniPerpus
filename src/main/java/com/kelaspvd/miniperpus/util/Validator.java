package com.kelaspvd.miniperpus.util;

import java.time.Year;

/**
 * Aturan validasi input form sesuai standar Pertemuan 12 dan Pertemuan 14.
 */
public class Validator {

    public static boolean kosong(String teks) {
        return teks == null || teks.trim().isEmpty();
    }

    /**
     * Password kuat: 8-50 karakter, tanpa spasi, mengandung huruf DAN angka.
     */
    public static boolean passwordKuat(String password) {
        return password != null && password.matches("^(?=.*[A-Za-z])(?=.*[0-9])\\S{8,50}$");
    }

    public static boolean usernameValid(String username) {
        return username != null && username.matches("^[a-zA-Z0-9._-]{3,30}$");
    }

    public static boolean angkaBulat(String teks) {
        if (kosong(teks)) return false;
        try {
            Integer.parseInt(teks.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean tahunTerbitValid(String teks) {
        if (!angkaBulat(teks)) return false;
        int tahun = Integer.parseInt(teks.trim());
        int maks = Year.now().getValue() + 1;
        return tahun >= 1900 && tahun <= maks;
    }

    public static boolean stokValid(String teks) {
        if (!angkaBulat(teks)) return false;
        return Integer.parseInt(teks.trim()) >= 0;
    }
}
