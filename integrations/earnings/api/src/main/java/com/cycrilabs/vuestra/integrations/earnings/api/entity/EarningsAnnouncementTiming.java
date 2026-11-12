package com.cycrilabs.vuestra.integrations.earnings.api.entity;

/**
 * Time of day earnings are announced, relative to the trading hours of the exchange.
 */
public enum EarningsAnnouncementTiming {
    BEFORE_MARKET_OPEN,
    DURING_MARKET_HOURS,
    AFTER_MARKET_CLOSE,
    /**
     * The provider does not tell the time.
     */
    UNKNOWN
}
