package com.cycrilabs.vuestra.bpm.api.processes.entity;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessRequestDTO<T> {
    @NotNull
    private T data;
    @NotNull
    private ProcessRequestMetadataDTO metadata;
}
