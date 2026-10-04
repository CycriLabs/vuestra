package com.cycrilabs.vuestra.accounting.api.accounts.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Details of an account of type {@link AccountType#CREDIT_CARD}.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreditCardDetailsDTO {
    @PositiveOrZero
    private BigDecimal availableCredit;
    @PositiveOrZero
    private BigDecimal minimumPayment;
    /**
     * Annual percentage rate in percent, e.g. {@code 19.99}.
     */
    @PositiveOrZero
    private BigDecimal apr;
    private LocalDate expirationDate;
    @PositiveOrZero
    private BigDecimal annualFee;
}
