package com.cycrilabs.vuestra.accounting.api.earnings.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Status and result of a run of the earnings synchronization. Every selected security is counted
 * at most once as succeeded, skipped or failed; securities that were not processed because the
 * run was stopped are counted in none of them.
 */
@Getter
@Setter
@NoArgsConstructor
public class EarningsSyncDTO {
    private EarningsSyncStatus status;
    private EarningsSyncTrigger trigger;
    /**
     * Id of the earnings data provider, e.g. {@code alpha-vantage}.
     */
    private String provider;
    /**
     * Whether securities whose earnings were synchronized recently were synchronized again.
     */
    private boolean force;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    /**
     * Number of selected securities: those on the watchlist or held in an investment account,
     * each counted once.
     */
    private int securities;
    /**
     * Number of securities whose earnings were read and stored.
     */
    private int succeeded;
    /**
     * Number of securities skipped because their earnings were synchronized within the refresh
     * interval.
     */
    private int skipped;
    /**
     * Number of securities whose earnings could not be read or stored.
     */
    private int failed;
    /**
     * Number of earnings events stored for the first time.
     */
    private int created;
    /**
     * Number of stored earnings events changed, e.g. reported, moved or corrected.
     */
    private int updated;
    /**
     * Latest time the earnings of any security were synchronized successfully, this run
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
    private List<EarningsSyncFailureDTO> failures = new ArrayList<>();
}
