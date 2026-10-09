package com.cycrilabs.vuestra.notes.core.notes.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class NoteExcerptTest {
    @Test
    void returnsEmptyExcerptForMissingText() {
        assertThat(NoteExcerpt.of(null, List.of())).isEmpty();
    }

    @Test
    void returnsShortTextUnchanged() {
        assertThat(NoteExcerpt.of("short text", List.of())).isEqualTo("short text");
        assertThat(NoteExcerpt.of("short text", List.of("text"))).isEqualTo("short text");
    }

    @Test
    void truncatesLongTextFromTheBeginning() {
        final String text = "a".repeat(300);
        final String excerpt = NoteExcerpt.of(text, List.of());
        assertThat(excerpt).hasSizeLessThanOrEqualTo(NoteExcerpt.MAX_LENGTH)
                .startsWith("aaa")
                .endsWith("…");
    }

    @Test
    void returnsWindowAroundFirstMatch() {
        final String text = "x".repeat(500) + " Needle " + "y".repeat(500);
        final String excerpt = NoteExcerpt.of(text, List.of("needle"));
        assertThat(excerpt).hasSizeLessThanOrEqualTo(NoteExcerpt.MAX_LENGTH)
                .startsWith("…")
                .endsWith("…")
                .contains("Needle");
    }

    @Test
    void usesFullWindowForMatchAtTheEnd() {
        final String text = "x".repeat(500) + " needle";
        final String excerpt = NoteExcerpt.of(text, List.of("needle"));
        assertThat(excerpt).hasSize(NoteExcerpt.MAX_LENGTH).startsWith("…").endsWith("needle");
    }

    @Test
    void fallsBackToBeginningIfNothingMatches() {
        final String text = "start " + "z".repeat(400);
        assertThat(NoteExcerpt.of(text, List.of("missing"))).startsWith("start");
    }
}
