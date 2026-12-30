package com.cycrilabs.vuestra.timelogs.api.logs.entity;

import java.time.Instant;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

@Getter
@Setter
@SuperBuilder
public class TimeLogRequestDTO extends PageRequestDTO {
    private String userId;
    private String businessIdentifier;
    private String businessType;
    private String businessModule;
    private Instant startTime;
    private Instant endTime;
}
