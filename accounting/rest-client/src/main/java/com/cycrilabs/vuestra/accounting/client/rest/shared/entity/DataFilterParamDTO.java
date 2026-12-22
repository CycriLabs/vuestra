package com.cycrilabs.vuestra.accounting.client.rest.shared.entity;

import java.time.LocalDate;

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
    private LocalDate startDate;
    @QueryParam("endDate")
    private LocalDate endDate;
    @QueryParam("desiredDataPoints")
    private Integer desiredDataPoints;
}
