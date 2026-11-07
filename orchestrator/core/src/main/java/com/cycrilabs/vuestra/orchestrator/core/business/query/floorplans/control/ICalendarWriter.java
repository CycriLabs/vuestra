package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * Writes iCalendar text (RFC 5545): content lines end with CRLF and are folded after 75 octets;
 * text values are escaped.
 */
final class ICalendarWriter {
    private static final String CRLF = "\r\n";
    private static final int MAX_LINE_OCTETS = 75;
    private static final DateTimeFormatter DATE = DateTimeFormatter.BASIC_ISO_DATE;
    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);

    private final StringBuilder out = new StringBuilder();

    ICalendarWriter begin(final String component) {
        return line("BEGIN:" + component);
    }

    ICalendarWriter end(final String component) {
        return line("END:" + component);
    }

    /**
     * A property with a value that is written as is, e.g. a date or a recurrence rule.
     */
    ICalendarWriter property(final String name, final String value) {
        return line(name + ":" + value);
    }

    /**
     * A property with a text value, which is escaped.
     */
    ICalendarWriter text(final String name, final String value) {
        return property(name, escape(value));
    }

    ICalendarWriter date(final String name, final LocalDate date) {
        return property(name + ";VALUE=DATE", DATE.format(date));
    }

    ICalendarWriter dates(final String name, final Collection<LocalDate> dates) {
        return property(name + ";VALUE=DATE",
                dates.stream().map(DATE::format).collect(Collectors.joining(",")));
    }

    ICalendarWriter dateTime(final String name, final Instant instant) {
        return property(name, DATE_TIME.format(instant));
    }

    static String date(final LocalDate date) {
        return DATE.format(date);
    }

    /**
     * Escapes backslashes, semicolons, commas and line breaks of a text value.
     */
    static String escape(final String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace(",", "\\,")
                .replace("\r\n", "\\n")
                .replace("\n", "\\n")
                .replace("\r", "\\n");
    }

    /**
     * Quotes a parameter value, e.g. a common name, if it contains characters that are not
     * allowed unquoted; double quotes are not allowed at all and are dropped.
     */
    static String param(final String value) {
        final String cleaned = value == null ? "" : value.replace("\"", "");
        return cleaned.matches("[^;:,]*") ? cleaned : "\"" + cleaned + "\"";
    }

    private ICalendarWriter line(final String line) {
        int octets = 0;
        final StringBuilder folded = new StringBuilder();
        for (int i = 0; i < line.length(); ) {
            final int codePoint = line.codePointAt(i);
            final String character = new String(Character.toChars(codePoint));
            final int length = character.getBytes(StandardCharsets.UTF_8).length;
            if (octets + length > MAX_LINE_OCTETS) {
                folded.append(CRLF).append(' ');
                // the leading space of a continuation line counts
                octets = 1;
            }
            folded.append(character);
            octets += length;
            i += Character.charCount(codePoint);
        }
        out.append(folded).append(CRLF);
        return this;
    }

    @Override
    public String toString() {
        return out.toString();
    }
}
