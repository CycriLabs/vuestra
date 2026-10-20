package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Sets the closing price of a security on a day in the currency of the security; an existing
 * price of that day is replaced. The price is a {@link SecurityPriceDTO#MANUAL_SOURCE manual} one.
 */
@Getter
@Setter
@NoArgsConstructor
public class SetSecurityPriceDTO {
    @NotNull
    private LocalDate date;
    @NotNull
    @Positive
    private BigDecimal price;
}
