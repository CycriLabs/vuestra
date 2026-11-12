package com.cycrilabs.vuestra.integrations.marketdata.api.entity;

/**
 * Current price and key figures of a security read together from a market-data provider.
 *
 * @param quote
 *         the current price; {@code null} if the provider has none
 * @param fundamentals
 *         the key figures; {@code null} if the provider has none
 */
public record SecurityMarketData(Quote quote, SecurityFundamentals fundamentals) {
}
