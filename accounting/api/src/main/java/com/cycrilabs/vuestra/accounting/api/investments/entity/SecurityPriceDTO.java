package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SecurityPriceDTO {
    /**
     * Source of a price set through {@code PUT /securities/{id}/prices}, e.g. entered by a user.
     */
    public static final String MANUAL_SOURCE = "MANUAL";

    private UUID securityId;
    private LocalDate date;
    private BigDecimal price;
    private String currency;
    /**
     * Time the provider quoted the price at; {@code null} for a manual price.
     */
    private Instant priceTime;
    /**
     * {@link #MANUAL_SOURCE} or the id of the market-data provider the price was retrieved from.
     */
    private String source;
}
