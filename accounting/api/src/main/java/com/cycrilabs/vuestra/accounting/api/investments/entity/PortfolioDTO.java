package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Holdings of an investment account with their market value, cost basis and gains. All amounts
 * are in the {@link #currency} of the account.
 */
@Getter
@Setter
@NoArgsConstructor
public class PortfolioDTO {
    private UUID accountId;
    private LocalDate date;
    private String currency;
    private BigDecimal cashBalance;
    private BigDecimal holdingsValue;
    /**
     * {@code cashBalance + holdingsValue}.
     */
    private BigDecimal totalValue;
    private BigDecimal costBasis;
    private BigDecimal unrealizedGain;
    /**
     * Realized gains of all positions, including closed ones.
     */
    private BigDecimal realizedGain;
    /**
     * Dividends received after fees, including those of closed positions.
     */
    private BigDecimal dividendIncome;
    private List<PositionDTO> positions;
}
