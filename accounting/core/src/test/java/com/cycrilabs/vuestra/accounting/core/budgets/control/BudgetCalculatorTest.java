package com.cycrilabs.vuestra.accounting.core.budgets.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.core.budgets.control.BudgetCalculator.Actuals;
import com.cycrilabs.vuestra.accounting.core.budgets.control.BudgetCalculator.CategoryResult;
import com.cycrilabs.vuestra.accounting.core.budgets.control.BudgetCalculator.Plan;
import com.cycrilabs.vuestra.accounting.core.budgets.control.BudgetCalculator.Result;

class BudgetCalculatorTest {
    private static final UUID HOUSING = UUID.randomUUID();
    private static final UUID FOOD = UUID.randomUUID();
    private static final UUID GROCERIES = UUID.randomUUID();
    private static final UUID RESTAURANTS = UUID.randomUUID();

    private static BigDecimal amount(final String value) {
        return new BigDecimal(value);
    }

    @Test
    void calculatesSpendingAllocationAndIncome() {
        final Map<UUID, BigDecimal> spending = new HashMap<>();
        spending.put(HOUSING, amount("1200"));
        spending.put(GROCERIES, amount("450"));
        spending.put(RESTAURANTS, amount("200"));
        spending.put(FOOD, amount("50"));
        spending.put(null, amount("100"));

        final Result result = BudgetCalculator.calculate(
                new Plan(amount("3000"), amount("4000"),
                        Map.of(HOUSING, amount("1200"), FOOD, amount("700"))),
                List.of(FOOD, HOUSING),
                Map.of(GROCERIES, FOOD, RESTAURANTS, FOOD),
                new Actuals(amount("3800"), amount("2000"), spending));

        assertThat(result.actualSpending()).isEqualByComparingTo("2000");
        assertThat(result.availableToSpend()).isEqualByComparingTo("1000");
        assertThat(result.allocatedSpending()).isEqualByComparingTo("1900");
        assertThat(result.availableToAllocate()).isEqualByComparingTo("1100");
        assertThat(result.remainingExpectedIncome()).isEqualByComparingTo("200");

        final CategoryResult food = result.categories().getFirst();
        assertThat(food.categoryId()).isEqualTo(FOOD);
        // subcategories roll up into their root category
        assertThat(food.actualSpending()).isEqualByComparingTo("700");
        assertThat(food.availableToSpend()).isEqualByComparingTo("0");
        assertThat(food.subcategorySpending())
                .containsOnlyKeys(GROCERIES, RESTAURANTS);
        assertThat(result.categories().get(1).availableToSpend()).isEqualByComparingTo("0");
    }

    @Test
    void leavesUnplannedAmountsEmpty() {
        final Result result = BudgetCalculator.calculate(new Plan(null, null, Map.of()),
                List.of(FOOD), Map.of(), new Actuals(amount("10"), amount("20"),
                        Map.of(FOOD, amount("20"))));

        assertThat(result.budgetedSpending()).isNull();
        assertThat(result.availableToSpend()).isNull();
        assertThat(result.availableToAllocate()).isNull();
        assertThat(result.remainingExpectedIncome()).isNull();
        assertThat(result.allocatedSpending()).isEqualByComparingTo("0");
        assertThat(result.categories().getFirst().availableToSpend()).isEqualByComparingTo("-20");
    }
}
