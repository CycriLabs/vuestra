package com.cycrilabs.vuestra.accounting.api.reports.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Net worth at the end of a day.
 */
@Getter
@Setter
@NoArgsConstructor
public class NetWorthPointDTO {
    private LocalDate date;
    /**
     * Sum of the balances of all asset accounts.
     */
    private BigDecimal assets;
    /**
     * Sum of the balances of all liability accounts, i.e. the amount owed.
     */
    private BigDecimal liabilities;
    /**
     * {@code assets - liabilities}.
     */
    private BigDecimal netWorth;
}
