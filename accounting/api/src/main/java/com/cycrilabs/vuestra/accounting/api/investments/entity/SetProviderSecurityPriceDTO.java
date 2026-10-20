package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Sets the price of a security on a day as retrieved from a market-data provider. It does not
 * overwrite a manual price of that day and replaces a provider price of that day only if it is
 * newer.
 */
@Getter
@Setter
@NoArgsConstructor
public class SetProviderSecurityPriceDTO extends SetSecurityPriceDTO {
    /**
     * Time the provider quoted the price at.
     */
    @NotNull
    private Instant priceTime;
    /**
     * Id of the provider; must not be {@link SecurityPriceDTO#MANUAL_SOURCE}.
     */
    @NotBlank
    private String source;
}
