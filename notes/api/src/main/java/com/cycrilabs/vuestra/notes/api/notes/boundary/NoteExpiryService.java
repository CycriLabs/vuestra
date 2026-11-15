package com.cycrilabs.vuestra.notes.api.notes.boundary;

import com.cycrilabs.vuestra.notes.api.notes.entity.NoteExpiryDTO;

/**
 * Moves the expired scratch notes of all users to the trash. Called regularly, e.g. by a batch
 * job; it needs no user.
 */
public interface NoteExpiryService {
    /**
     * Moves every active note whose expiry time has passed to the trash.
     *
     * @return the number of notes moved
     */
    NoteExpiryDTO expireNotes();
}
