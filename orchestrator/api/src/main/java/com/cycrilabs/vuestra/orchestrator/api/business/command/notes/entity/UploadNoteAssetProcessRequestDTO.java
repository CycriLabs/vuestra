package com.cycrilabs.vuestra.orchestrator.api.business.command.notes.entity;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;

@Getter
@Setter
public class UploadNoteAssetProcessRequestDTO {
    private UploadedFile file;
    private ProcessRequestDTO<CreateNoteAssetDTO> payload;
}
