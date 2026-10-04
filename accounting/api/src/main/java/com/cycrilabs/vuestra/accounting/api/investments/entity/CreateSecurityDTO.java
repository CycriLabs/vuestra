package com.cycrilabs.vuestra.accounting.api.investments.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.validation.constraints.IsoCurrency;

@Getter
@Setter
@NoArgsConstructor
public class CreateSecurityDTO {
    @NotBlank
    private String ticker;
    @NotBlank
    private String name;
    /**
     * ISO 10383 operating MIC of the exchange, e.g. {@code XNAS}; empty for instruments that are
     * not traded on an exchange.
     */
    @Pattern(regexp = "[A-Z0-9]{4}")
    private String exchangeOperatingMic;
    /**
     * ISO 3166 alpha-2 country code.
     */
    @Pattern(regexp = "[A-Z]{2}")
    private String countryCode;
    /**
     * Currency of the prices of the security.
     */
    @NotNull
    @IsoCurrency
    private String currency;
}
