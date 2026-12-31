package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;

@Getter
@Setter
public class AttachReceiptProcessRequestDTO {
    private UploadedFile receipt;
    private ProcessRequestDTO<AttachReceiptDTO> payload;
}
