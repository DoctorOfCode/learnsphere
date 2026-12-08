package com.learnsphere.util;

import com.learnsphere.model.Exportable;
import java.util.List;

/**
 * Generates RFC-4180 compliant CSV output for {@link Exportable} collections
 * while neutralizing spreadsheet formula injection prefixes.
 */
public final class CsvExportUtil {

    private CsvExportUtil() {
    }

    public static String toCsv(List<? extends Exportable> rows, List<String> fallbackHeaders) {
        StringBuilder sb = new StringBuilder();
        List<String> headers = (rows != null && !rows.isEmpty())
                ? rows.get(0).getCsvHeaders()
                : fallbackHeaders;

        if (headers != null && !headers.isEmpty()) {
            appendRow(sb, headers);
        }
        if (rows != null) {
            for (Exportable row : rows) {
                appendRow(sb, row.toCsvRow());
            }
        }
        return sb.toString();
    }

    private static void appendRow(StringBuilder sb, List<String> cells) {
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeCell(cells.get(i)));
        }
        sb.append("\r\n");
    }

    /**
     * Escapes quotes and prefixes dangerous formula trigger characters (=, +, -, @, tab, CR)
     * — including after leading whitespace — with a single quote so spreadsheet tools
     * cannot execute embedded formulas.
     */
    public static String escapeCell(String raw) {
        if (raw == null) {
            return "\"\"";
        }
        String sanitized = raw;
        String trimmedLeading = sanitized.stripLeading();
        if (!sanitized.isEmpty()) {
            char firstRaw = sanitized.charAt(0);
            char firstTrimmed = trimmedLeading.isEmpty() ? firstRaw : trimmedLeading.charAt(0);
            if (isFormulaTrigger(firstRaw) || isFormulaTrigger(firstTrimmed)) {
                sanitized = "'" + sanitized;
            }
        }
        sanitized = sanitized.replace("\"", "\"\"");
        return "\"" + sanitized + "\"";
    }

    private static boolean isFormulaTrigger(char ch) {
        return ch == '=' || ch == '+' || ch == '-' || ch == '@' || ch == '\t' || ch == '\r';
    }
}
