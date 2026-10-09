package com.cycrilabs.vuestra.notes.api.notebooks.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class NotebookDTO extends BaseDTO {
    private UUID id;
    private String name;
    private String color;
    private String icon;
    private UUID parentId;
    private int orderIndex;
    /**
     * Number of active, non-expired notes in the notebook.
     */
    private long noteCount;
}
