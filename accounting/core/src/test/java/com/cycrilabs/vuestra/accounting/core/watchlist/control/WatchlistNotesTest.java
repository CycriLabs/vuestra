package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry;

class WatchlistNotesTest {
    private static final LocalDateTime EARLIER = LocalDateTime.of(2026, 11, 1, 8, 0);
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 11, 9, 30);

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

    private static WatchlistEntry entry(final String notes, final LocalDateTime notesUpdated) {
        final WatchlistEntry entry = new WatchlistEntry();
        entry.setNotes(notes);
        entry.setNotesUpdated(notesUpdated);
        return entry;
    }
}
