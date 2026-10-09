package com.cycrilabs.vuestra.notes.core.notes.entity;

import java.util.UUID;

/**
 * Number of notes within a notebook.
 */
public record NotebookCount(UUID notebookId, Long count) {
}
