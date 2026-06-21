package com.cycrilabs.vuestra.accounting.api.transactions.entity;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateTransactionItemDTO {
    /**
     * Internal unique identifier of the transaction item. Can be used to update an existing item.
     */
    private UUID id;
    private UUID categoryId;
    private String description;
    private BigDecimal amount;
}
