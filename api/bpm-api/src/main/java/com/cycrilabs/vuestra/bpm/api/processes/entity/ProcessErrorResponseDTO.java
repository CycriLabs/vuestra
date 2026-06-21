package com.cycrilabs.vuestra.bpm.api.processes.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessErrorResponseDTO {
    private Object data;
    private ProcessResponseMetadataDTO metadata;
}
