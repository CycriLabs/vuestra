package com.cycrilabs.vuestra.notes.api.notebooks.entity;

import java.util.UUID;

import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Partial update of a notebook. Fields that are {@code null} remain unchanged.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateNotebookDTO {
    @Size(max = 255)
    private String name;
    @Size(max = 255)
    private String color;
    @Size(max = 255)
    private String icon;
    private Integer orderIndex;
    private UUID parentId;
    /**
     * If set, the notebook is moved to the top level.
     */
    private boolean clearParent;
}
