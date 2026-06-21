package com.cycrilabs.vuestra.timelogs.api.logs.entity;

import java.time.LocalDateTime;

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
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String description;
}
