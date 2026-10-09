package com.cycrilabs.vuestra.notes.api.notes.entity;

/**
 * Specifies how a version of a note was created.
 */
public enum NoteVersionKind {
    /**
     * Snapshot taken automatically by the system, e.g. before an update or a restore.
     */
    AUTO,
    /**
     * Snapshot explicitly requested by the user.
     */
    MANUAL
}
