package com.cycrilabs.vuestra.accounting.api.transactions.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateDraftTransactionItemDTO {
    /**
     * Identifier of an item of the transaction.
     */
    @NotNull
    private UUID id;
    /**
     * Amount with the same sign and currency as the amount of the transaction.
     */
    @NotNull
    private BigDecimal amount;
}
