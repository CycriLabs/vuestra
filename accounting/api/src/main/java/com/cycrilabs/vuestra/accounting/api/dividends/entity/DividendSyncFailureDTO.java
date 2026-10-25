package com.cycrilabs.vuestra.accounting.api.dividends.entity;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Security whose dividends could not be synchronized.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DividendSyncFailureDTO {
    private UUID securityId;
    /**
     * Ticker of the security; {@code null} if the security does not exist.
     */
    private String ticker;
    private String message;
}
