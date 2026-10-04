package com.cycrilabs.vuestra.accounting.api.valuations.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Balance of an account as reported by the institution, e.g. on a bank statement.
 */
@Getter
@Setter
@NoArgsConstructor
public class ReconcileAccountDTO {
    @NotNull
    private LocalDate date;
    /**
     * Actual balance at the end of the {@link #date}.
     */
    @NotNull
    private BigDecimal balance;
    private String notes;
}
