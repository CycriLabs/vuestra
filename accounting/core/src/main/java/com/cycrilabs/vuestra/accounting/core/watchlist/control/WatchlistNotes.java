package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import java.time.LocalDateTime;
import java.util.Objects;

import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry;

/**
 * Rules for the notes of watchlist entries.
 */
final class WatchlistNotes {
    private WatchlistNotes() {
    }

    /**
     * The note without leading and trailing whitespace; {@code null} for a blank note.
     */
    static String normalize(final String notes) {
        if (notes == null || notes.isBlank()) {
            return null;
        }
        return notes.strip();
    }

    /**
     * Sets the normalized note on the entry and records when it changed; a note that does not
     * change keeps its time, and a cleared note has no time.
     */
    static void apply(final WatchlistEntry entry, final String notes, final LocalDateTime now) {
        final String normalized = normalize(notes);
        if (Objects.equals(normalized, entry.getNotes())) {
            return;
        }
        entry.setNotes(normalized);
        entry.setNotesUpdated(normalized == null ? null : now);
    }
}
