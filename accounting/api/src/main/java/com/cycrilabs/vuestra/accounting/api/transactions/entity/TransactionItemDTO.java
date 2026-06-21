package com.cycrilabs.vuestra.accounting.api.transactions.entity;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class TransactionItemDTO extends BaseDTO {
    /**
     * Internal unique identifier of the transaction item. Can be used to reference it in the
     * system.
     */
    private UUID id;
    private CategoryDTO category;
    private String description;
    private BigDecimal amount;
}
