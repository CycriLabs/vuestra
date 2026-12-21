package com.cycrilabs.vuestra.mcp.core.infrastructure;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import io.quarkiverse.mcp.server.ToolCallException;

/**
 * Parses the dates models pass to tools.
 */
public final class Dates {
    private Dates() {
    }

    /**
     * Parses an ISO date ({@code 2026-12-31}) or date-time ({@code 2026-12-31T17:00}).
     *
     * @param kind what is parsed, for the error message, e.g. "due date"
     * @param value the value given by the model, may be {@code null} or blank
     * @return the date-time, a date at the start of the day; {@code null} for no value
     * @throws ToolCallException if the value is no ISO date or date-time
     */
    public static LocalDateTime parse(final String kind, final String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        final String text = value.strip();
        try {
            return text.contains("T") ? LocalDateTime.parse(text)
                                      : LocalDate.parse(text).atStartOfDay();
        } catch (final DateTimeParseException e) {
            throw new ToolCallException(String.format(
                    "Invalid %s '%s': use an ISO date like 2026-12-31", kind, value), e);
        }
    }
}
