package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry;

class WatchlistNotesTest {
    private static final Instant EARLIER = Instant.parse("2026-11-01T08:00:00Z");
    private static final Instant NOW = Instant.parse("2026-11-11T09:30:00Z");

    @Test
    void trimsTheNoteAndKeepsLineBreaksInside() {
        assertThat(WatchlistNotes.normalize("  Buy below 80 €\nWait for Q3  \n"))
                .isEqualTo("Buy below 80 €\nWait for Q3");
    }

    @Test
    void treatsABlankNoteAsNoNote() {
        assertThat(WatchlistNotes.normalize(null)).isNull();
        assertThat(WatchlistNotes.normalize("")).isNull();
        assertThat(WatchlistNotes.normalize(" \n\t ")).isNull();
    }

    @Test
    void setsANewNoteWithTheTimeOfTheChange() {
        final WatchlistEntry entry = new WatchlistEntry();

        WatchlistNotes.apply(entry, " Dividend candidate ", NOW);

        assertThat(entry.getNotes()).isEqualTo("Dividend candidate");
        assertThat(entry.getNotesUpdated()).isEqualTo(NOW);
    }

    @Test
    void replacesAChangedNoteWithTheTimeOfTheChange() {
        final WatchlistEntry entry = entry("Dividend candidate", EARLIER);

        WatchlistNotes.apply(entry, "Buy below 80 €", NOW);

        assertThat(entry.getNotes()).isEqualTo("Buy below 80 €");
        assertThat(entry.getNotesUpdated()).isEqualTo(NOW);
    }

    @Test
    void keepsTheTimeOfANoteThatDoesNotChange() {
        final WatchlistEntry entry = entry("Dividend candidate", EARLIER);

        WatchlistNotes.apply(entry, "Dividend candidate  ", NOW);

        assertThat(entry.getNotes()).isEqualTo("Dividend candidate");
        assertThat(entry.getNotesUpdated()).isEqualTo(EARLIER);
    }

    @Test
    void clearsTheNoteAndItsTimeForABlankNote() {
        final WatchlistEntry entry = entry("Dividend candidate", EARLIER);

        WatchlistNotes.apply(entry, "   ", NOW);

        assertThat(entry.getNotes()).isNull();
        assertThat(entry.getNotesUpdated()).isNull();
    }

    @Test
    void leavesAnEntryWithoutNoteUnchangedForABlankNote() {
        final WatchlistEntry entry = new WatchlistEntry();

        WatchlistNotes.apply(entry, null, NOW);

        assertThat(entry.getNotes()).isNull();
        assertThat(entry.getNotesUpdated()).isNull();
    }

    private static WatchlistEntry entry(final String notes, final Instant notesUpdated) {
        final WatchlistEntry entry = new WatchlistEntry();
        entry.setNotes(notes);
        entry.setNotesUpdated(notesUpdated);
        return entry;
    }
}
