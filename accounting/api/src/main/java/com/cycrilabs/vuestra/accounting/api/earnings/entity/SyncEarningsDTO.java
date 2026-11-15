package com.cycrilabs.vuestra.accounting.api.earnings.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Runs a synchronization of the earnings of the watched and held securities.
 */
@Getter
@Setter
@NoArgsConstructor
public class SyncEarningsDTO {
    /**
     * Whether securities whose earnings were synchronized within the refresh interval are
     * synchronized as well.
     */
    private boolean force;
    /**
     * What started the run, shown with its result; {@code MANUAL} if not given, e.g.
     * {@code SCHEDULED} for a run started on a schedule.
     */
    private EarningsSyncTrigger trigger;
}
