package com.cycrilabs.vuestra.notes.core.notes.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.notes.api.notes.entity.NoteStatus;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteType;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;
import com.cycrilabs.vuestra.notes.core.notes.entity.Note;

class NoteMapperTest {
    private final NoteMapper mapper = new NoteMapperImpl();

    private static Note note() {
        final Note note = new Note();
        note.setName("Ideas");
        note.setContent("<p>Ideas</p>");
        note.setStatus(NoteStatus.ACTIVE);
        note.setType(NoteType.PAGE);
        note.setBody("{}");
        note.setPinned(true);
        return note;
    }

    @Test
    void appliesTheGivenFields() {
        final Note note = note();
        final UpdateNoteDTO update = new UpdateNoteDTO();
        update.setType(NoteType.CANVAS);
        update.setBody("{\"strokes\":[]}");
        update.setPinned(Boolean.FALSE);

        mapper.patchDTO(update, note);

        assertThat(note.getType()).isEqualTo(NoteType.CANVAS);
        assertThat(note.getBody()).isEqualTo("{\"strokes\":[]}");
        assertThat(note.isPinned()).isFalse();
    }

    @Test
    void keepsTheFieldsThatAreNotGiven() {
        final Note note = note();

        mapper.patchDTO(new UpdateNoteDTO(), note);

        assertThat(note.getName()).isEqualTo("Ideas");
        assertThat(note.getContent()).isEqualTo("<p>Ideas</p>");
        assertThat(note.getStatus()).isEqualTo(NoteStatus.ACTIVE);
        assertThat(note.getType()).isEqualTo(NoteType.PAGE);
        assertThat(note.getBody()).isEqualTo("{}");
        assertThat(note.isPinned()).isTrue();
    }
}
