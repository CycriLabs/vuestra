package com.cycrilabs.vuestra.accounting.core.budgets.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.budgets.entity.InvalidBudgetException;

class BudgetMonthTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 10, 4);

    @Test
    void coversTheWholeMonth() {
        final BudgetMonth month = BudgetMonth.parse("2026-02");

        assertThat(month.startDate()).isEqualTo(LocalDate.of(2026, 2, 1));
        assertThat(month.endDate()).isEqualTo(LocalDate.of(2026, 2, 28));
        assertThat(month).hasToString("2026-02");
    }

    @Test
    void rejectsMalformedMonths() {
        assertThatThrownBy(() -> BudgetMonth.parse("10/2026"))
                .isInstanceOf(InvalidBudgetException.class);
        assertThatThrownBy(() -> BudgetMonth.parse(null))
                .isInstanceOf(InvalidBudgetException.class);
    }

    @Test
    void supportsTwoYearsBackOrTheFirstEntryAndOneYearAhead() {
        assertThatCode(() -> BudgetMonth.parse("2024-10").validate(null, TODAY))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> BudgetMonth.parse("2024-09").validate(null, TODAY))
                .isInstanceOf(InvalidBudgetException.class);
        assertThatCode(() -> BudgetMonth.parse("2020-01")
                .validate(LocalDate.of(2020, 1, 15), TODAY)).doesNotThrowAnyException();
        assertThatCode(() -> BudgetMonth.parse("2027-10").validate(null, TODAY))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> BudgetMonth.parse("2027-11").validate(null, TODAY))
                .isInstanceOf(InvalidBudgetException.class);
    }
}
