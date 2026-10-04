package com.cycrilabs.vuestra.accounting.api.budgets.entity;

import java.math.BigDecimal;

import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateBudgetDTO {
    @PositiveOrZero
    private BigDecimal budgetedSpending;
    @PositiveOrZero
    private BigDecimal expectedIncome;
}
