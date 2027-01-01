package com.cycrilabs.vuestra.notes.core.notebooks.boundary;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.notes.core.notebooks.entity.Notebook;

class NotebooksRepositoryTest {
    private static final String CREATOR = "creator";

    @Test
    void notebookBelongsToItsCreator() {
        final Notebook notebook = notebook(CREATOR);

        assertThat(NotebooksRepository.isVisible(notebook, CREATOR)).isTrue();
        assertThat(NotebooksRepository.isVisible(notebook, "other-user")).isFalse();
        assertThat(NotebooksRepository.isVisible(notebook, null)).isFalse();
    }

    @Test
    void notebookWithoutCreatorBelongsToNobody() {
        final Notebook notebook = notebook(null);

        assertThat(NotebooksRepository.isVisible(notebook, CREATOR)).isFalse();
        assertThat(NotebooksRepository.isVisible(notebook, null)).isFalse();
    }

    private static Notebook notebook(final String creator) {
        final Notebook notebook = new Notebook();
        notebook.setCreator(creator);
        return notebook;
    }
}
