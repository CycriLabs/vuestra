package com.cycrilabs.vuestra.accounting.api.dividends.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Runs a synchronization of the dividends of the held securities.
 */
@Getter
@Setter
@NoArgsConstructor
public class SyncDividendsDTO {
    /**
     * Whether securities whose dividends were synchronized within the refresh interval are
     * synchronized as well.
     */
    private boolean force;
    /**
     * What started the run, shown with its result; {@code MANUAL} if not given, e.g.
     * {@code SCHEDULED} for a run started on a schedule.
     */
    private DividendSyncTrigger trigger;
}
