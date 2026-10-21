package com.cycrilabs.vuestra.accounting.core.marketdata.control;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.QuoteDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;

/**
 * Current price and key figures of a security read together from a market-data provider.
 *
 * @param quote
 *         the current price; {@code null} if the provider has none
 * @param fundamentals
 *         the key figures without {@code securityId}; {@code null} if the provider has none
 */
public record SecurityMarketData(QuoteDTO quote, SecurityFundamentalsDTO fundamentals) {
}
