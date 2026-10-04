package com.cycrilabs.vuestra.accounting.api.valuations.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Sets the balance of an account to an absolute amount at the end of a day, e.g. the opening
 * balance, the estimated value of a property or a balance confirmed by a bank statement.
 */
@Getter
@Setter
@NoArgsConstructor
public class ValuationDTO extends BaseDTO {
    private UUID id;
    private UUID accountId;
    private ValuationKind kind;
    private LocalDate date;
    /**
     * Balance of the account at the end of the {@link #date}, following the balance sign
     * convention of the account.
     */
    private BigDecimal amount;
    private String currency;
    private String name;
    private String notes;
}
