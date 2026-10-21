package com.cycrilabs.vuestra.orchestrator.api.business.command.notes.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateNoteAssetDTO {
    /**
     * Name shown for the asset; defaults to the name of the uploaded file.
     */
    private String fileName;
    /**
     * MIME type used if the uploaded file has none.
     */
    private String mimeType;
}
