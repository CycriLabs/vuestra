package com.cycrilabs.vuestra.timelogs.api.logs.entity;

import java.time.Instant;

import lombok.Getter;
import lombok.Setter;

/**
 * Aggregated time log summary data.
 */
@Getter
@Setter
public class TimeLogSummaryDTO {
    private String userId;
    private String businessIdentifier;
    private String businessType;
    private String businessModule;
    private Instant startTime;
    private Instant endTime;
    private Long totalDurationMinutes;
    private Double totalDurationHours;
    private Long entryCount;
}
