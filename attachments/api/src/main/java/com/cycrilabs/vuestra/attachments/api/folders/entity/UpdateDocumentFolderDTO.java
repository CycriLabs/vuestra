package com.cycrilabs.vuestra.attachments.api.folders.entity;

import java.util.UUID;

import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Partial update of a folder. Fields that are {@code null} remain unchanged, a blank name is
 * ignored.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateDocumentFolderDTO {
    @Size(max = 255)
    private String name;
    private UUID parentId;
    /**
     * If set, the folder is moved to the top level.
     */
    private boolean clearParent;
}
