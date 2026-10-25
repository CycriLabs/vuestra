package com.cycrilabs.vuestra.accounting.api.dividends.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Starts a synchronization of the dividends of the held securities.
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
}
