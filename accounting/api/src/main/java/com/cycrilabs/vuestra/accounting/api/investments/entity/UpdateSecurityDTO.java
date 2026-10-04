package com.cycrilabs.vuestra.accounting.api.investments.entity;

import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.validation.constraints.Isin;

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
    /**
     * ISO 6166 International Securities Identification Number, e.g. {@code US0378331005}.
     */
    @Isin
    private String isin;
    private AssetClass assetClass;
    private AssetSubClass assetSubClass;
}
