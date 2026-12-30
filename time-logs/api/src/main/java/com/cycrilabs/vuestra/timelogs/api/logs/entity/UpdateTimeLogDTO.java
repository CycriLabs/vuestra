package com.cycrilabs.vuestra.timelogs.api.logs.entity;

import java.time.Instant;

import lombok.Getter;
import lombok.Setter;

/**
 * Request for updating an existing time log entry.
 */
@Getter
@Setter
public class UpdateTimeLogDTO {
    private String businessModule;
    private String businessType;
    private String businessIdentifier;
    private Instant startTime;
    private Instant endTime;
    private String description;
}
