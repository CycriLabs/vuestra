package com.cycrilabs.vuestra.accounting.api.watchlist.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;

/**
 * Latest known price of a watched security.
 */
@Getter
@Setter
@NoArgsConstructor
public class WatchlistPriceDTO {
    private BigDecimal value;
    private String currency;
    private LocalDate date;
    /**
     * Time the provider quoted the price at; {@code null} for a manual price.
     */
    private Instant time;
    /**
     * {@link SecurityPriceDTO#MANUAL_SOURCE} or the id of the market-data provider.
     */
    private String source;
    /**
     * Whether the price is older than {@code vuestra.accounting.watchlist.price-stale-after-days}.
     */
    private boolean stale;
}
