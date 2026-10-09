package com.cycrilabs.vuestra.notes.api.notebooks.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateNotebookDTO {
    @NotBlank
    @Size(max = 255)
    private String name;
    @Size(max = 255)
    private String color;
    @Size(max = 255)
    private String icon;
    private UUID parentId;
    private int orderIndex;
}
