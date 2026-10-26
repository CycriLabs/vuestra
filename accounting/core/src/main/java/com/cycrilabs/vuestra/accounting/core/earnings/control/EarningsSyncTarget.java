package com.cycrilabs.vuestra.accounting.core.earnings.control;

import java.time.Instant;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

/**
 * Security whose earnings are synchronized, detached from the database.
 *
 * @param lastSuccessAt
 *         time its earnings were last synchronized successfully; {@code null} if never
 */
public record EarningsSyncTarget(UUID securityId, String ticker, InstrumentIdentity identity,
                                 Instant lastSuccessAt) {
}
