package com.cycrilabs.vuestra.accounting.api.earnings.entity;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Security of the earnings calendar.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EarningsSecurityDTO {
    private UUID securityId;
    private String ticker;
    private String name;
    /**
     * ISIN; {@code null} if unknown.
     */
    private String isin;
    /**
     * ISO 10383 operating MIC of the exchange; {@code null} if not traded on an exchange.
     */
    private String exchangeOperatingMic;
    /**
     * Whether the security is on the watchlist.
     */
    private boolean watched;
    /**
     * Whether the security is held today in any investment account.
     */
    private boolean owned;
}
