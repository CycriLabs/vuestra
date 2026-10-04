package com.cycrilabs.vuestra.accounting.api.investments.entity;

import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Ticker, exchange and currency identify the security and cannot be changed.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateSecurityDTO {
    private String name;
    @Pattern(regexp = "[A-Z]{2}")
    private String countryCode;
}
