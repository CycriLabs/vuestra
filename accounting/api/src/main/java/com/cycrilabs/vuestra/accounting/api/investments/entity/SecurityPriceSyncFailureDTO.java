package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Security whose price could not be synchronized.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SecurityPriceSyncFailureDTO {
    private UUID securityId;
    /**
     * Ticker of the security; {@code null} if the security does not exist.
     */
    private String ticker;
    private String message;
}
