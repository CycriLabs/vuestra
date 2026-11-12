package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.util.UUID;

import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentIdentity;

/**
 * Security whose price is synchronized, detached from the database.
 *
 * @param currency
 *         currency of the prices of the security
 */
public record SecurityPriceSyncTarget(UUID securityId, String ticker, String currency,
                                      InstrumentIdentity identity) {
}
