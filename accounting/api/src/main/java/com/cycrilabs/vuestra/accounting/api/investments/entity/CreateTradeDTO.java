package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Buys or sells a security or records a dividend in an investment or crypto account. The cash of
 * the account changes by the traded value (converted into the currency of the account at the
 * trade date) and the fee.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreateTradeDTO {
    @NotNull
    private UUID securityId;
    @NotNull
    private TradeType type;
    @NotNull
    private LocalDate date;
    /**
     * Traded quantity; for dividends the quantity the dividend is paid for.
     */
    @NotNull
    @Positive
    private BigDecimal qty;
    /**
     * Price per unit in the currency of the security; for dividends the dividend per unit.
     */
    @NotNull
    @Positive
    private BigDecimal price;
    /**
     * Fees in the currency of the account.
     */
    @PositiveOrZero
    private BigDecimal fee;
    private String notes;
    /**
     * Tags to add to the trade.
     */
    private Set<UUID> tagIds;
}
