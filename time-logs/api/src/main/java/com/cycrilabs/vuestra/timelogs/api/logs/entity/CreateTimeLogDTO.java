package com.cycrilabs.vuestra.timelogs.api.logs.entity;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

/**
 * Request for creating a new time log entry.
 */
@Getter
@Setter
public class CreateTimeLogDTO {
    @NotBlank(message = "Business identifier is required")
    private String businessIdentifier;
    @NotBlank(message = "Business entity is required")
    private String businessType;
    @NotBlank(message = "Business module is required")
    private String businessModule;
    @NotNull(message = "Start time is required")
    private Instant startTime;
    private Instant endTime;
    private String description;
    @NotBlank
    private String userId;
    @NotBlank
    private String creator;
}
