package com.kelaspvd.miniperpus.model;

import java.time.LocalDateTime;

/**
 * Satu catatan aktivitas sistem pada halaman Log Aktivitas (Tugas 15 No. 2).
 */
public record LogAktivitas(
        int idLog,
        LocalDateTime waktu,
        String userTampil,
        String aksi,
        String keterangan
) {
}
