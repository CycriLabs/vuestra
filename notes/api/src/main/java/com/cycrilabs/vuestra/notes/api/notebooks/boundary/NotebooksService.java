package com.cycrilabs.vuestra.notes.api.notebooks.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.notes.api.notebooks.entity.CreateNotebookDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.NotebookDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.UpdateNotebookDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Notebooks group the standalone notes of a user. Notebooks are private to their creator.
 */
public interface NotebooksService {
    ListDTO<NotebookDTO> readAll();

    NotebookDTO read(UUID id) throws DataNotFoundException;

    NotebookDTO create(CreateNotebookDTO notebook) throws DataNotFoundException;

    NotebookDTO update(UUID id, UpdateNotebookDTO notebook) throws DataNotFoundException;

    /**
     * Checks whether the given parent can be assigned to the notebook without creating a cycle.
     *
     * @throws DataNotFoundException if the parent or one of its ancestors is not found
     */
    boolean isValidParent(UUID id, UUID parentId) throws DataNotFoundException;

    /**
     * Deletes the notebook. Its notes are moved to the inbox, its child notebooks to the parent
     * of the deleted notebook.
     */
    void delete(UUID id) throws DataNotFoundException;
}
