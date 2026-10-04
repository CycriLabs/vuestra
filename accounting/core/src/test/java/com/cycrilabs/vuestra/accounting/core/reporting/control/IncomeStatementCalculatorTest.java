package com.cycrilabs.vuestra.accounting.core.reporting.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.core.reporting.control.IncomeStatementCalculator.CategoryAmount;
import com.cycrilabs.vuestra.accounting.core.reporting.control.IncomeStatementCalculator.Result;
import com.cycrilabs.vuestra.accounting.core.reporting.control.IncomeStatementCalculator.StatementEntry;
import com.cycrilabs.vuestra.accounting.core.reporting.control.IncomeStatementCalculator.Totals;
import com.cycrilabs.vuestra.accounting.core.reporting.entity.FlowType;

class IncomeStatementCalculatorTest {
    private static final UUID CHECKING = UUID.randomUUID();
    private static final UUID SALARY = UUID.randomUUID();
    private static final UUID GROCERIES = UUID.randomUUID();
    private static final UUID HOUSEHOLD = UUID.randomUUID();
    private static final UUID REWE = UUID.randomUUID();
    private static final UUID VACATION = UUID.randomUUID();

    private static BigDecimal amount(final String value) {
        return new BigDecimal(value);
    }

    @Test
    void sumsIncomeAndExpensesAsPositiveTotals() {
        final Result result = IncomeStatementCalculator.calculate(List.of(
                new StatementEntry(FlowType.INCOME, amount("4000"), CHECKING, null, Set.of(),
                        List.of(new CategoryAmount(SALARY, amount("4000")))),
                new StatementEntry(FlowType.EXPENSE, amount("-120"), CHECKING, REWE,
                        Set.of(VACATION), List.of(
                        new CategoryAmount(GROCERIES, amount("-100")),
                        new CategoryAmount(HOUSEHOLD, amount("-20")))),
                new StatementEntry(FlowType.EXPENSE, amount("-30"), CHECKING, null, Set.of(),
                        List.of(new CategoryAmount(null, amount("-30"))))));

        assertThat(result.total()).isEqualTo(new Totals(amount("4000"), amount("150")));
        assertThat(result.total().net()).isEqualByComparingTo("3850");
        // split transactions count with the category of each item
        assertThat(result.categories().get(GROCERIES).expense()).isEqualByComparingTo("100");
        assertThat(result.categories().get(HOUSEHOLD).expense()).isEqualByComparingTo("20");
        assertThat(result.categories().get(null).expense()).isEqualByComparingTo("30");
        assertThat(result.merchants().get(REWE).expense()).isEqualByComparingTo("120");
        assertThat(result.merchants().get(null).expense()).isEqualByComparingTo("30");
        assertThat(result.accounts().get(CHECKING).income()).isEqualByComparingTo("4000");
        assertThat(result.tags()).containsOnlyKeys(VACATION);
    }

    @Test
    void returnsZeroTotalsWithoutEntries() {
        final Result result = IncomeStatementCalculator.calculate(List.of());

        assertThat(result.total()).isEqualTo(Totals.ZERO);
        assertThat(result.categories()).isEmpty();
    }
}
