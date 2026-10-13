package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.math.BigDecimal;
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
     * Latest known price in the currency of the security; {@code null} if no price is known.
     */
    private BigDecimal latestPrice;
    private LocalDate latestPriceDate;
}
