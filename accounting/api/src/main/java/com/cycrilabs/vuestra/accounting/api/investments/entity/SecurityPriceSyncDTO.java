package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Status and result of a run of the security-price synchronization. Every selected security is
 * counted at most once as succeeded or failed; securities that were not processed because the run
 * was stopped are counted in neither.
 */
@Getter
@Setter
@NoArgsConstructor
public class SecurityPriceSyncDTO {
    private SecurityPriceSyncStatus status;
    private SecurityPriceSyncTrigger trigger;
    /**
     * Id of the market-data provider the prices were read from, e.g. {@code yfinance}.
     */
    private String provider;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    /**
     * Number of selected securities.
     */
    private int securities;
    /**
     * Number of securities whose quote was retrieved and applied; a quote does not replace a
     * manual or newer price of its day.
     */
    private int succeeded;
    /**
     * Number of securities whose quote could not be retrieved or saved.
     */
    private int failed;
    /**
     * End of the last run, this one included, that {@code SUCCEEDED} or
     * {@code PARTIALLY_FAILED}; {@code null} if there was none since the start of the application.
     * The time of the last success of a single security is kept at the security.
     */
    private LocalDateTime lastSuccessAt;
    /**
     * Reason the run was stopped or failed as a whole; {@code null} otherwise.
     */
    private String error;
    /**
     * Failed securities; the number of entries is limited.
     */
    private List<SecurityPriceSyncFailureDTO> failures = new ArrayList<>();
}
