package com.cycrilabs.vuestra.notes.core.notes.control;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.cycrilabs.vuestra.notes.core.notes.entity.Note;

/**
 * Notes attached to a business entity are visible to everyone. Standalone notes belong to their
 * creator.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NoteVisibility {
    /**
     * Checks whether the given user sees and changes the note.
     *
     * @param user the current user, {@code null} only sees notes on business entities
     */
    public static boolean isVisible(final Note note, final String user) {
        return note.getBusinessModule() != null
                || user != null && user.equals(note.getCreator());
    }
}
