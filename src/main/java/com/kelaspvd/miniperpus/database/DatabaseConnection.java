package com.kelaspvd.miniperpus.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.prefs.Preferences;

/**
 * Mengelola konfigurasi dan koneksi database MySQL menggunakan Preferences.
 */
public class DatabaseConnection {

    private static final String NAMA_DB = "pvd_miniperpus";
    private static final Preferences INGATAN = Preferences.userRoot().node("miniperpus/koneksi");

    private static String host = INGATAN.get("host", "localhost");
    private static String port = INGATAN.get("port", "3306");
    private static String user = INGATAN.get("user", "root");
    private static String password = INGATAN.get("password", "");

    public static Connection getConnection() throws SQLException {
        return buka(host, port, user, password);
    }

    /**
     * Menguji akun baru terlebih dahulu sebelum menyimpannya ke Preferences.
     */
    public static void ubahKoneksi(String hostBaru, String portBaru,
                                   String userBaru, String passwordBaru) throws SQLException {
        try (Connection conn = buka(hostBaru, portBaru, userBaru, passwordBaru)) {
            host = hostBaru;
            port = portBaru;
            user = userBaru;
            password = passwordBaru;
        }
        INGATAN.put("host", host);
        INGATAN.put("port", port);
        INGATAN.put("user", user);
        INGATAN.put("password", password);
    }

    private static Connection buka(String h, String p, String u, String pw) throws SQLException {
        String url = "jdbc:mysql://" + h + ":" + p + "/" + NAMA_DB
                + "?useSSL=false&allowPublicKeyRetrieval=true"
                + "&serverTimezone=Asia/Jakarta"
                + "&connectTimeout=5000";
        return DriverManager.getConnection(url, u, pw);
    }

    public static boolean aksesDitolak(SQLException e) {
        return "28000".equals(e.getSQLState());
    }

    public static String jelaskan(SQLException e) {
        String kode = e.getSQLState() == null ? "" : e.getSQLState();
        if (aksesDitolak(e)) {
            return "User atau password MySQL di komputer ini berbeda. "
                    + "Isi yang benar, lalu klik Sambungkan.";
        }
        if (kode.startsWith("08")) {
            return "MySQL tidak menjawab. Pastikan MySQL sudah Start, lalu klik Sambungkan.";
        }
        if (e.getErrorCode() == 1049) {
            return "Database " + NAMA_DB + " belum ada. Import dulu file .sql-nya, lalu klik Sambungkan.";
        }
        if (e.getErrorCode() == 1044) {
            return "User ini belum diberi hak atas database " + NAMA_DB + ".";
        }
        return "Koneksi gagal: " + e.getMessage();
    }

    public static String getHost() { return host; }
    public static String getPort() { return port; }
    public static String getUser() { return user; }
}
