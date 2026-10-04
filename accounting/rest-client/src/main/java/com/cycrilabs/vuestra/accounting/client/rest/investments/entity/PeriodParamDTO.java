package com.cycrilabs.vuestra.accounting.client.rest.investments.entity;

import java.time.LocalDate;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PeriodParamDTO {
    @QueryParam("startDate")
    private LocalDate startDate;
    @QueryParam("endDate")
    private LocalDate endDate;
}
