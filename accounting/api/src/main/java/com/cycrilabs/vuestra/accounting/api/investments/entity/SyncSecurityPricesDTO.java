package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.util.Set;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Runs a synchronization of the prices of securities. Without security ids, the watched
 * securities are synchronized.
 */
@Getter
@Setter
@NoArgsConstructor
public class SyncSecurityPricesDTO {
    /**
     * Securities to synchronize; {@code null} or empty for the watched securities. Unknown ids are
     * reported as failures of the run.
     */
    private Set<UUID> securityIds;
    /**
     * What started the run, shown with its result; {@code MANUAL} if not given, e.g.
     * {@code SCHEDULED} for a run started on a schedule.
     */
    private SecurityPriceSyncTrigger trigger;
}
