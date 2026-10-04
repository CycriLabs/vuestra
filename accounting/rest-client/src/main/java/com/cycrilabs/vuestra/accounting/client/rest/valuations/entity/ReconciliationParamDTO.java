package com.cycrilabs.vuestra.accounting.client.rest.valuations.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ReconciliationParamDTO {
    @NotNull
    @QueryParam("date")
    private LocalDate date;
    @NotNull
    @QueryParam("balance")
    private BigDecimal balance;
}
