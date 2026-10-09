package com.cycrilabs.vuestra.orchestrator.api.business.command.notes.entity;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateNoteAssetDTO {
    @NotBlank
    private String fileName;
    @NotBlank
    private String mimeType;
}
