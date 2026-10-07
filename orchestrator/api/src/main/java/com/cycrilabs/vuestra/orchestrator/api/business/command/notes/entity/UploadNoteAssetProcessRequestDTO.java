package com.cycrilabs.vuestra.orchestrator.api.business.command.notes.entity;

import java.io.InputStream;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteAssetDTO;

@Getter
@Setter
public class UploadNoteAssetProcessRequestDTO {
    private InputStream file;
    private ProcessRequestDTO<CreateNoteAssetDTO> payload;
}
