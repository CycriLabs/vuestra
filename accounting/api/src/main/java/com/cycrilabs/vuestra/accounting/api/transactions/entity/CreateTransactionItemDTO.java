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
public class CreateTransactionItemDTO {
    /**
     * Transaction item category.
     */
    private UUID categoryId;
    private String description;
    @NotNull
    private BigDecimal amount;
}
