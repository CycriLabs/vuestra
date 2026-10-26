package com.cycrilabs.vuestra.accounting.core.earnings.alphavantage.control;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads CSV as answered by Alpha Vantage: comma separated, fields with commas in double quotes,
 * double quotes within them doubled, lines ended by CRLF or LF.
 */
final class Csv {
    private Csv() {
    }

    /**
     * The rows of the CSV with their fields; blank lines are skipped.
     */
    static List<List<String>> parse(final String csv) {
        final List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        final StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < csv.length(); i++) {
            final char c = csv.charAt(i);
            if (quoted) {
                if (c == '"' && i + 1 < csv.length() && csv.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else if (c == '"') {
                    quoted = false;
                } else {
                    field.append(c);
                }
            } else if (c == '"') {
                quoted = true;
            } else if (c == ',') {
                row.add(field.toString());
                field.setLength(0);
            } else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < csv.length() && csv.charAt(i + 1) == '\n') {
                    i++;
                }
                row.add(field.toString());
                field.setLength(0);
                add(rows, row);
                row = new ArrayList<>();
            } else {
                field.append(c);
            }
        }
        row.add(field.toString());
        add(rows, row);
        return rows;
    }

    private static void add(final List<List<String>> rows, final List<String> row) {
        if (row.size() > 1 || !row.get(0).isBlank()) {
            rows.add(row);
        }
    }
}
