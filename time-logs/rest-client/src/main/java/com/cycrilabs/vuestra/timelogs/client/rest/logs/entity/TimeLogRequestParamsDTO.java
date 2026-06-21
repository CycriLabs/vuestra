package com.cycrilabs.vuestra.timelogs.client.rest.logs.entity;

import java.time.LocalDateTime;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;

/**
 * Query parameters for time log filtering.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class TimeLogRequestParamsDTO extends ListRequestParamDTO {
    @QueryParam("user")
    private String userId;
    @QueryParam("businessIdentifier")
    private String businessIdentifier;
    @QueryParam("businessType")
    private String businessType;
    @QueryParam("businessModule")
    private String businessModule;
    @QueryParam("startTime")
    private LocalDateTime startTime;
    @QueryParam("endTime")
    private LocalDateTime endTime;
}
