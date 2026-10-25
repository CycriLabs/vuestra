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
     * Whether an icon of the security, e.g. its company logo, is served by
     * {@code GET securities/{id}/icon}: {@code true} if one is stored, {@code false} if there is
     * none, {@code null} if it has not been looked up yet (the endpoint then looks it up).
     */
    private Boolean hasIcon;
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
