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
    private String isin;
    /**
     * URL the icon of the security, e.g. the company logo, is loaded from; {@code null} if none
     * is available. The image itself can still be missing (404), so clients need a fallback.
     */
    private String iconUrl;
    private TradeType type;
    private LocalDate date;
    /**
     * Traded quantity (always positive); for dividends the quantity they were paid for.
     */
    private BigDecimal qty;
    /**
     * Price per unit in the currency of the security; for dividends the dividend per unit.
     */
    private BigDecimal price;
    /**
     * Traded value in the {@link #currency} of the account.
     */
    private BigDecimal value;
    private BigDecimal fee;
    /**
     * Cash effect on the account (negative for buys, positive for sells and dividends).
     */
    private BigDecimal amount;
    private String currency;
    private String name;
    private String notes;
}
