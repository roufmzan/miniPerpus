package com.kelaspvd.miniperpus.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Utilitas pemformatan mata uang Rupiah dan ekspor data ke file CSV.
 */
public class FormatUtil {

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    public static String rupiah(long nominal) {
        NumberFormat nf = NumberFormat.getIntegerInstance(ID_LOCALE);
        return "Rp" + nf.format(nominal);
    }

    public static void tulisCsv(File file, String[] header, List<String[]> rows) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            // BOM UTF-8 agar Microsoft Excel membaca karakter dengan rapi
            bw.write('\uFEFF');
            bw.write(gabungBarisCsv(header));
            bw.newLine();
            for (String[] row : rows) {
                bw.write(gabungBarisCsv(row));
                bw.newLine();
            }
        }
    }

    private static String gabungBarisCsv(String[] cols) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cols.length; i++) {
            if (i > 0) sb.append(',');
            String val = cols[i] == null ? "" : cols[i];
            if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
                val = "\"" + val.replace("\"", "\"\"") + "\"";
            }
            sb.append(val);
        }
        return sb.toString();
    }
}
