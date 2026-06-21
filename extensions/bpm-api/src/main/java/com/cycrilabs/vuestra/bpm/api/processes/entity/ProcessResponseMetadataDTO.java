package com.cycrilabs.vuestra.bpm.api.processes.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessResponseMetadataDTO {
    /**
     * The ID of the executed process.
     */
    protected String processId;
    /**
     * The name of the executed process.
     */
    protected String processInstanceId;
    /**
     * The process' (initial) start time.
     */
    protected LocalDateTime processStartTime;
}
