package com.cycrilabs.vuestra.notes.core.notes.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.notes.core.notes.entity.Note;

class NoteVisibilityTest {
    private static final String CREATOR = "creator";
    private static final String OTHER_USER = "other-user";

    @Test
    void standaloneNoteBelongsToItsCreator() {
        final Note note = note(null, CREATOR);

        assertThat(NoteVisibility.isVisible(note, CREATOR)).isTrue();
        assertThat(NoteVisibility.isVisible(note, OTHER_USER)).isFalse();
    }

    @Test
    void standaloneNoteWithoutCreatorBelongsToNobody() {
        final Note note = note(null, null);

        assertThat(NoteVisibility.isVisible(note, CREATOR)).isFalse();
        assertThat(NoteVisibility.isVisible(note, null)).isFalse();
    }

    @Test
    void onlyNotesOnBusinessEntitiesAreVisibleWithoutUser() {
        assertThat(NoteVisibility.isVisible(note(null, CREATOR), null)).isFalse();
        assertThat(NoteVisibility.isVisible(note("ACCOUNTING", CREATOR), null)).isTrue();
    }

    @Test
    void noteOnBusinessEntityIsVisibleToEveryone() {
        for (final String creator : new String[] { CREATOR, null }) {
            final Note note = note("ACCOUNTING", creator);

            assertThat(NoteVisibility.isVisible(note, CREATOR)).isTrue();
            assertThat(NoteVisibility.isVisible(note, OTHER_USER)).isTrue();
            assertThat(NoteVisibility.isVisible(note, null)).isTrue();
        }
    }

    private static Note note(final String businessModule, final String creator) {
        final Note note = new Note();
        note.setBusinessModule(businessModule);
        note.setCreator(creator);
        return note;
    }
}
