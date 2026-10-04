package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class TradeDTO extends BaseDTO {
    private UUID id;
    private UUID accountId;
    private UUID securityId;
    private String ticker;
    private TradeType type;
    private LocalDate date;
    /**
     * Traded quantity (always positive).
     */
    private BigDecimal qty;
    /**
     * Price per unit in the currency of the security.
     */
    private BigDecimal price;
    /**
     * Traded value in the {@link #currency} of the account.
     */
    private BigDecimal value;
    private BigDecimal fee;
    /**
     * Cash effect on the account (negative for buys).
     */
    private BigDecimal amount;
    private String currency;
    private String name;
    private String notes;
}
