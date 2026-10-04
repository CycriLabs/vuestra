package com.cycrilabs.vuestra.accounting.api.valuations.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Comparison of the calculated balance of an account with its actual balance.
 */
@Getter
@Setter
@NoArgsConstructor
public class ReconciliationDTO {
    private LocalDate date;
    /**
     * Balance calculated from the entries of the account.
     */
    private BigDecimal calculatedBalance;
    /**
     * Balance reported by the institution.
     */
    private BigDecimal actualBalance;
    /**
     * {@code actualBalance - calculatedBalance}; zero if the account is reconciled.
     */
    private BigDecimal difference;
}
