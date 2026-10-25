package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;

/**
 * Open position in a security. Amounts are in the currency of the account unless stated
 * otherwise.
 */
@Getter
@Setter
@NoArgsConstructor
public class PositionDTO {
    private UUID securityId;
    private String ticker;
    private String name;
    private String isin;
    private AssetClass assetClass;
    private AssetSubClass assetSubClass;
    /**
     * Whether an icon of the security, e.g. its company logo, is served by
     * {@code GET securities/{id}/icon}: {@code true} if one is stored, {@code false} if there is
     * none, {@code null} if it has not been looked up yet (the endpoint then looks it up).
     */
    private Boolean hasIcon;
    private BigDecimal qty;
    /**
     * Latest price per unit in the {@link #priceCurrency}.
     */
    private BigDecimal price;
    private String priceCurrency;
    private BigDecimal marketValue;
    /**
     * Cost of the open quantity including fees (weighted average).
     */
    private BigDecimal costBasis;
    private BigDecimal averageCost;
    /**
     * {@code marketValue - costBasis}.
     */
    private BigDecimal unrealizedGain;
    /**
     * {@code unrealizedGain / costBasis}; {@code null} without cost.
     */
    private BigDecimal unrealizedGainPercent;
    private BigDecimal realizedGain;
    /**
     * Dividends received from the security after fees.
     */
    private BigDecimal dividends;
    /**
     * Share of the position in the market value of all holdings.
     */
    private BigDecimal allocation;
}
