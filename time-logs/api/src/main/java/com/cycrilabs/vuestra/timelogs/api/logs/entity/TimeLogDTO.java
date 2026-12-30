package com.cycrilabs.vuestra.timelogs.api.logs.entity;

import java.time.Instant;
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
    private Instant startTime;
    private Instant endTime;
    private String description;
}
