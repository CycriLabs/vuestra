package com.cycrilabs.vuestra.accounting.api.earnings.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Starts a synchronization of the earnings of the watched and held securities.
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
}
