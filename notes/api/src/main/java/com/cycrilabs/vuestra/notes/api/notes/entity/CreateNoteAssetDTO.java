package com.cycrilabs.vuestra.notes.api.notes.entity;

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
