package com.kelaspvd.miniperpus.util;

import java.security.SecureRandom;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Pengelolaan hashing BCrypt, verifikasi password, dan pembuat password sementara.
 */
public class PasswordUtil {

    private static final int KEKUATAN = 12;
    private static final String KARAKTER = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";

    public static String hash(String passwordPolos) {
        return BCrypt.hashpw(passwordPolos, BCrypt.gensalt(KEKUATAN));
    }

    public static boolean cocok(String passwordPolos, String hashTersimpan) {
        if (passwordPolos == null || !sudahHash(hashTersimpan)) {
            return false;
        }
        return BCrypt.checkpw(passwordPolos, hashTersimpan);
    }

    public static boolean sudahHash(String teks) {
        return teks != null && teks.matches("^\\$2[aby]\\$\\d{2}\\$.{53}$");
    }

    /**
     * Membuat password sementara acak 8 karakter yang mengandung minimal huruf dan angka.
     */
    public static String buatSementara() {
        SecureRandom acak = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(KARAKTER.charAt(acak.nextInt(KARAKTER.length())));
        }
        return sb.toString();
    }
}
