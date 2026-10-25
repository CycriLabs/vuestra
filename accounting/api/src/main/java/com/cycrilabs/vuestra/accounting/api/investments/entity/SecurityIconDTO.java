package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Icon of a security, e.g. its company logo.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SecurityIconDTO {
    private UUID securityId;
    /**
     * URL the icon is loaded from; {@code null} if none is available, e.g. because the icons are
     * disabled or the identifiers of the security are not enough to resolve one. The image itself
     * can still be missing (404), so clients need a fallback.
     */
    private String iconUrl;
}
