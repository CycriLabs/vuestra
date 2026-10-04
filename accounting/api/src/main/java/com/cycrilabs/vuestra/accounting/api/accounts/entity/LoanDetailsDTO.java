package com.cycrilabs.vuestra.accounting.api.accounts.entity;

import java.math.BigDecimal;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Details of an account of type {@link AccountType#LOAN}.
 */
@Getter
@Setter
@NoArgsConstructor
public class LoanDetailsDTO {
    private LoanRateType rateType;
    /**
     * Interest rate in percent, e.g. {@code 3.5}.
     */
    @PositiveOrZero
    private BigDecimal interestRate;
    @Positive
    private Integer termMonths;
    /**
     * Amount originally borrowed.
     */
    @PositiveOrZero
    private BigDecimal initialBalance;
}
