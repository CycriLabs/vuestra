package com.cycrilabs.vuestra.notes.api.notes.entity;

/**
 * The kind of editor a note is created with. The content of a note is interpreted by the
 * frontend depending on this type.
 */
public enum NoteType {
    /**
     * Document consisting of blocks like rich text, handwriting, images, audio recordings,
     * files and references to other notes. Notes created via business entities (e.g. in
     * transactions) are pages consisting of the HTML content only.
     */
    PAGE,
    /**
     * Infinite whiteboard for handwriting and freely placed images and text.
     */
    CANVAS,
    /**
     * Collection of sources (web links, quotes, images and files) for a question, each with a
     * comment and citation. The content contains the synthesis written by the user.
     */
    RESEARCH,
    /**
     * A single uploaded PDF document that is annotated with highlights, comments, handwriting
     * and bookmarks. The content contains additional notes on the document.
     */
    PDF
}
