package com.cycrilabs.vuestra.accounting.api.valuations.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Creates a {@link ValuationKind#CURRENT_ANCHOR current value} of an account.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreateValuationDTO {
    @NotNull
    private LocalDate date;
    /**
     * Balance of the account at the end of the {@link #date}.
     */
    @NotNull
    private BigDecimal amount;
    /**
     * Optional name; "Valuation" if not provided.
     */
    private String name;
    private String notes;
    /**
     * Tags to add to the valuation.
     */
    private Set<UUID> tagIds;
}
