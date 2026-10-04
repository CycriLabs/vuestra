package com.cycrilabs.vuestra.accounting.api.budgets.entity;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Suggestions for a budget derived from the past months. They are never applied automatically.
 */
@Getter
@Setter
@NoArgsConstructor
public class BudgetSuggestionsDTO {
    private String month;
    private String currency;
    private BudgetSuggestionDTO income;
    private BudgetSuggestionDTO spending;
    private List<BudgetSuggestionDTO> categories;
}
