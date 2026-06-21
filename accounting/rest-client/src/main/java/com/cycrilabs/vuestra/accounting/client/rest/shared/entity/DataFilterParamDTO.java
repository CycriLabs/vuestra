package com.cycrilabs.vuestra.accounting.client.rest.shared.entity;

import java.time.LocalDateTime;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class DataFilterParamDTO {
    @QueryParam("startDate")
    private LocalDateTime startDate;
    @QueryParam("endDate")
    private LocalDateTime endDate;
    @QueryParam("desiredDataPoints")
    private Integer desiredDataPoints;
}
