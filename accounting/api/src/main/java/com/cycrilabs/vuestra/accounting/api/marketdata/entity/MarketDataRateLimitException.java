package com.cycrilabs.vuestra.accounting.api.marketdata.entity;

/**
 * Exception thrown when the market data provider rejects a request because too many requests were
 * sent; further requests are expected to be rejected as well for a while.
 */
public class MarketDataRateLimitException extends MarketDataUnavailableException {
    public MarketDataRateLimitException(final String message) {
        super(message);
    }
}
