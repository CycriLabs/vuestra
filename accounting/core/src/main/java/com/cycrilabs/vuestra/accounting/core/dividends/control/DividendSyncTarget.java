package com.cycrilabs.vuestra.accounting.core.dividends.control;

import java.time.Instant;
import java.util.UUID;

import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentIdentity;

/**
 * Security whose dividends are synchronized, detached from the database.
 *
 * @param lastSuccessAt
 *         time its dividends were last synchronized successfully; {@code null} if never
 */
public record DividendSyncTarget(UUID securityId, String ticker, InstrumentIdentity identity,
                                 Instant lastSuccessAt) {
}
