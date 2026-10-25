package com.cycrilabs.vuestra.accounting.api.dividends.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Status and result of a run of the dividend synchronization. Every selected security is counted
 * at most once as succeeded, skipped or failed; securities that were not processed because the
 * run was stopped are counted in none of them.
 */
@Getter
@Setter
@NoArgsConstructor
public class DividendSyncDTO {
    private DividendSyncStatus status;
    private DividendSyncTrigger trigger;
    /**
     * Id of the dividend data provider, e.g. {@code alpha-vantage}.
     */
    private String provider;
    /**
     * Whether securities whose dividends were synchronized recently were synchronized again.
     */
    private boolean force;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    /**
     * Number of selected securities: those held in an investment account.
     */
    private int securities;
    /**
     * Number of securities whose dividends were read and stored.
     */
    private int succeeded;
    /**
     * Number of securities skipped because their dividends were synchronized within the refresh
     * interval.
     */
    private int skipped;
    /**
     * Number of securities whose dividends could not be read or stored.
     */
    private int failed;
    /**
     * Number of dividend events stored for the first time.
     */
    private int created;
    /**
     * Number of stored dividend events changed, e.g. paid or corrected.
     */
    private int updated;
    /**
     * Latest time the dividends of any security were synchronized successfully, this run
     * included; {@code null} if never.
     */
    private LocalDateTime lastSuccessAt;
    /**
     * Reason the run was stopped or failed as a whole; {@code null} otherwise.
     */
    private String error;
    /**
     * Failed securities; the number of entries is limited.
     */
    private List<DividendSyncFailureDTO> failures = new ArrayList<>();
}
