package com.cycrilabs.vuestra.accounting.core.transactions.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;

class TransactionsDataServiceImplTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    @Test
    void includesTheTransactionsOfTheLastDay() {
        final List<DataPointDTO> points = TransactionsDataServiceImpl.accumulate(
                List.of(transaction(DAY.plusDays(4), "-20"), transaction(DAY, "100"),
                        transaction(DAY.plusDays(1), "-30"), transaction(DAY.plusDays(1), "-5")),
                List.of(DAY, DAY.plusDays(2), DAY.plusDays(4)));

        assertThat(points).extracting(DataPointDTO::getDate)
                .containsExactly(DAY, DAY.plusDays(2), DAY.plusDays(4));
        assertThat(points).extracting(DataPointDTO::getValue)
                .containsExactly(new BigDecimal("100"), new BigDecimal("65"),
                        new BigDecimal("45"));
    }

    private static Transaction transaction(final LocalDate date, final String amount) {
        final Transaction transaction = new Transaction();
        transaction.setDate(date);
        transaction.setAmount(new BigDecimal(amount));
        return transaction;
    }
}
