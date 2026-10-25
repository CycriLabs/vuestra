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
     * URL the icon of the security, e.g. the company logo, is loaded from; {@code null} if none
     * is available. The image itself can still be missing (404), so clients need a fallback.
     */
    private String iconUrl;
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
