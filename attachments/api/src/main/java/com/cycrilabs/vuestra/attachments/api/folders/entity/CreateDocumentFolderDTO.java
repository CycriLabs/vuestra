package com.cycrilabs.vuestra.attachments.api.folders.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateDocumentFolderDTO {
    @NotBlank
    @Size(max = 255)
    private String name;
    private UUID parentId;
}
