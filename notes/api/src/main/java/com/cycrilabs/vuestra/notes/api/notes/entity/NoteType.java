package com.cycrilabs.vuestra.notes.api.notes.entity;

/**
 * The kind of editor a note is created with. The content of a note is interpreted by the
 * frontend depending on this type.
 */
public enum NoteType {
    PAGE, CANVAS, RESEARCH, PDF
}
