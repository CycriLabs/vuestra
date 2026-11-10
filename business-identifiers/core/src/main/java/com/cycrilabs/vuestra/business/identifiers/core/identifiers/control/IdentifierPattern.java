package com.cycrilabs.vuestra.business.identifiers.core.identifiers.control;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.IllegalFormatException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.cycrilabs.vuestra.business.identifiers.api.definitions.boundary.InvalidIdentifierPatternException;

/**
 * Pattern of a business identifier. {@code <number>} is replaced by the number formatted with
 * the {@link java.util.Formatter} format of the definition ({@value #DEFAULT_FORMAT} if empty),
 * any other {@code <...>} by the creation date in that {@link DateTimeFormatter} pattern.
 *
 * <p>{@code MY-KEY-<yyyy>-<number>} with the format {@code %04d} renders {@code MY-KEY-2026-0001}.
 */
public final class IdentifierPattern {
    public static final String NUMBER_PLACEHOLDER = "<number>";
    public static final String DEFAULT_FORMAT = "%d";

    private static final Pattern PLACEHOLDER = Pattern.compile("<([^<>]+)>");
    private static final String NUMBER = "number";
    private static final LocalDate SAMPLE_DATE = LocalDate.of(2000, 1, 1);

    private sealed interface Part permits TextPart, NumberPart, DatePart {
    }

    private record TextPart(String text) implements Part {
    }

    private record NumberPart() implements Part {
    }

    private record DatePart(DateTimeFormatter formatter) implements Part {
    }

    private final List<Part> parts;
    private final String format;

    private IdentifierPattern(final List<Part> parts, final String format) {
        this.parts = parts;
        this.format = format;
    }

    /**
     * The pattern with {@code -<number>} appended if it has no number placeholder, the layout of
     * patterns from before placeholders existed.
     */
    public static String normalize(final String pattern) {
        return pattern.contains(NUMBER_PLACEHOLDER) ? pattern : pattern + "-" + NUMBER_PLACEHOLDER;
    }

    /**
     * @param format
     *         {@link java.util.Formatter} format of the number, {@value #DEFAULT_FORMAT} if empty
     * @throws InvalidIdentifierPatternException
     *         if the pattern does not contain {@code <number>} exactly once, has a placeholder
     *         that is no date pattern or the format cannot format the number
     */
    public static IdentifierPattern parse(final String pattern, final String format)
            throws InvalidIdentifierPatternException {
        final List<Part> parts = new ArrayList<>();
        int numbers = 0;
        int end = 0;
        final Matcher matcher = PLACEHOLDER.matcher(pattern);
        while (matcher.find()) {
            if (matcher.start() > end) {
                parts.add(new TextPart(pattern.substring(end, matcher.start())));
            }
            final String placeholder = matcher.group(1);
            if (NUMBER.equals(placeholder)) {
                numbers++;
                parts.add(new NumberPart());
            } else {
                parts.add(new DatePart(dateFormatter(placeholder)));
            }
            end = matcher.end();
        }
        if (end < pattern.length()) {
            parts.add(new TextPart(pattern.substring(end)));
        }
        if (numbers != 1) {
            throw new InvalidIdentifierPatternException("The pattern \"" + pattern
                    + "\" must contain " + NUMBER_PLACEHOLDER + " exactly once.");
        }
        return new IdentifierPattern(List.copyOf(parts), numberFormat(format));
    }

    /**
     * The date parts of the identifiers created at the date. The number restarts when it
     * changes; empty if the pattern has no date placeholder.
     */
    public String period(final LocalDate date) {
        return parts.stream()
                .filter(DatePart.class::isInstance)
                .map(part -> ((DatePart) part).formatter().format(date))
                .collect(Collectors.joining("/"));
    }

    /**
     * The identifier with the number, created at the date.
     */
    public String render(final long number, final LocalDate date) {
        final StringBuilder identifier = new StringBuilder();
        for (final Part part : parts) {
            switch (part) {
                case TextPart text -> identifier.append(text.text());
                case NumberPart ignored ->
                        identifier.append(String.format(Locale.ROOT, format, number));
                case DatePart datePart -> identifier.append(datePart.formatter().format(date));
            }
        }
        return identifier.toString();
    }

    private static DateTimeFormatter dateFormatter(final String placeholder)
            throws InvalidIdentifierPatternException {
        try {
            final DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern(placeholder, Locale.ROOT);
            // a date has no time of day, so patterns like "HH" fail only when formatting
            formatter.format(SAMPLE_DATE);
            return formatter;
        } catch (final IllegalArgumentException | DateTimeException e) {
            throw new InvalidIdentifierPatternException("The placeholder <" + placeholder
                    + "> is neither " + NUMBER_PLACEHOLDER + " nor a date pattern.");
        }
    }

    private static String numberFormat(final String format)
            throws InvalidIdentifierPatternException {
        final String numberFormat = format == null || format.isBlank() ? DEFAULT_FORMAT : format;
        try {
            // a format without the number would give every identifier the same text
            if (String.format(Locale.ROOT, numberFormat, 1L)
                    .equals(String.format(Locale.ROOT, numberFormat, 2L))) {
                throw new InvalidIdentifierPatternException(
                        "The format \"" + numberFormat + "\" does not contain the number.");
            }
        } catch (final IllegalFormatException e) {
            throw new InvalidIdentifierPatternException(
                    "The format \"" + numberFormat + "\" cannot format a whole number.");
        }
        return numberFormat;
    }
}
