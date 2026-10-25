package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Tradable instrument, identified by its ticker and the operating MIC of its exchange.
 */
@Getter
@Setter
@NoArgsConstructor
public class SecurityDTO extends BaseDTO {
    private UUID id;
    private String ticker;
    private String name;
    private String exchangeOperatingMic;
    private String countryCode;
    private String currency;
    private String isin;
    private AssetClass assetClass;
    private AssetSubClass assetSubClass;
    /**
     * Whether an icon of the security, e.g. its company logo, is served by
     * {@code GET securities/{id}/icon}: {@code true} if one is stored, {@code false} if there is
     * none, {@code null} if it has not been looked up yet (the endpoint then looks it up).
     */
    private Boolean hasIcon;
    /**
     * Latest known price in the currency of the security; {@code null} if no price is known.
     */
    private BigDecimal latestPrice;
    private LocalDate latestPriceDate;
    /**
     * Time the provider quoted the latest price at; {@code null} for a manual price.
     */
    private Instant latestPriceTime;
    /**
     * {@link SecurityPriceDTO#MANUAL_SOURCE} or the id of the provider of the latest price.
     */
    private String latestPriceSource;
}
