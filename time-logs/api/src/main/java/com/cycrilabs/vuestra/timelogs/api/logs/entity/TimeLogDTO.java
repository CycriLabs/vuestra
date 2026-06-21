package com.cycrilabs.vuestra.timelogs.api.logs.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Entity representing a time log entry.
 */
@Getter
@Setter
public class TimeLogDTO extends BaseDTO {
    private UUID id;
    private String userId;
    private String businessIdentifier;
    private String businessType;
    private String businessModule;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String description;
}
