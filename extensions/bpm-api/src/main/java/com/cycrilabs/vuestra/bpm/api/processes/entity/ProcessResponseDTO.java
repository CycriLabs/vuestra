package com.cycrilabs.vuestra.bpm.api.processes.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessResponseDTO<T> {
    private T data;
    private ProcessResponseMetadataDTO metadata;
}
