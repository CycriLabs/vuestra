package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Icon of a security, e.g. its company logo, as read from the icon provider.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SecurityIconDTO {
    private UUID securityId;
    /**
     * Media type of the image, e.g. {@code image/png}.
     */
    private String mediaType;
    private byte[] content;
    /**
     * Time the icon was read from the provider.
     */
    private Instant retrievedAt;
}
