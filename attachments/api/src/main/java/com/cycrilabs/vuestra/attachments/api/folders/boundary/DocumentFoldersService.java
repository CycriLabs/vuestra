package com.cycrilabs.vuestra.attachments.api.folders.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.attachments.api.folders.entity.CreateDocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.DocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.UpdateDocumentFolderDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Folders organize attachments in a hierarchy of any depth. An attachment is in at most one
 * folder.
 */
public interface DocumentFoldersService {
    /**
     * @return all folders ordered by name
     */
    ListDTO<DocumentFolderDTO> readAll();

    DocumentFolderDTO read(UUID id) throws DataNotFoundException;

    DocumentFolderDTO create(CreateDocumentFolderDTO folder) throws DataNotFoundException;

    DocumentFolderDTO update(UUID id, UpdateDocumentFolderDTO folder)
            throws DataNotFoundException;

    /**
     * Checks whether the given parent can be assigned to the folder without creating a cycle.
     *
     * @throws DataNotFoundException if the parent or one of its ancestors is not found
     */
    boolean isValidParent(UUID id, UUID parentId) throws DataNotFoundException;

    /**
     * Deletes the folder. Its attachments and child folders are moved to the parent of the
     * deleted folder.
     */
    void delete(UUID id) throws DataNotFoundException;
}
