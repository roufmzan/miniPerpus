package com.kelaspvd.miniperpus.util;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Penanganan kesalahan terpusat agar aplikasi tidak crash tanpa pesan yang jelas.
 */
public class ErrorHandler {

    private static final Logger LOG = Logger.getLogger(ErrorHandler.class.getName());

    public static void database(String konteks, Exception e) {
        LOG.log(Level.SEVERE, "Kesalahan database saat " + konteks, e);
        String detail = e.getMessage() == null ? "Kesalahan tidak diketahui." : e.getMessage();
        if (detail.contains("Communications link failure") || detail.contains("Connection refused")) {
            AlertHelper.error("Koneksi Database Terputus",
                    "Tidak dapat terhubung ke MySQL saat " + konteks + ".\nPastikan server MySQL aktif.");
        } else {
            AlertHelper.error("Kesalahan Database",
                    "Terjadi kesalahan saat " + konteks + ":\n" + detail);
        }
    }

    public static void umum(String konteks, Exception e) {
        LOG.log(Level.SEVERE, "Kesalahan aplikasi saat " + konteks, e);
        String detail = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        AlertHelper.error("Terjadi Kesalahan",
                "Gagal " + konteks + ":\n" + detail);
    }
}
