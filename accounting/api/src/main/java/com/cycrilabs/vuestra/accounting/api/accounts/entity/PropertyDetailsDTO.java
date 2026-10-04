package com.cycrilabs.vuestra.accounting.api.accounts.entity;

import java.math.BigDecimal;

import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Details of an account of type {@link AccountType#PROPERTY}.
 */
@Getter
@Setter
@NoArgsConstructor
public class PropertyDetailsDTO {
    @Positive
    private Integer yearBuilt;
    @Positive
    private BigDecimal areaValue;
    private AreaUnit areaUnit;
}
