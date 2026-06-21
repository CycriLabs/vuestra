package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity;

import java.io.InputStream;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;

@Getter
@Setter
public class AttachReceiptProcessRequestDTO {
    private InputStream attachment;
    private ProcessRequestDTO<AttachReceiptDTO> payload;
}
