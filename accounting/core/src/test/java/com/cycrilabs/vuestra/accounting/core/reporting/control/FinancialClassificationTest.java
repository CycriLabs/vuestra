package com.cycrilabs.vuestra.accounting.core.reporting.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeType;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Trade;
import com.cycrilabs.vuestra.accounting.core.reporting.entity.Classification;
import com.cycrilabs.vuestra.accounting.core.reporting.entity.FlowType;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.valuations.entity.Valuation;

class FinancialClassificationTest {
    @ParameterizedTest(name = "{0} {1} -> {2}, reports={3}, budget={4}")
    @CsvSource({
            "STANDARD,       4000, INCOME,   true,  true",
            "STANDARD,       -450, EXPENSE,  true,  true",
            "FUNDS_MOVEMENT, 1000, TRANSFER, false, false",
            "FUNDS_MOVEMENT, -1000, TRANSFER, false, false",
            "CC_PAYMENT,     -800, TRANSFER, false, false",
            "CC_PAYMENT,     800,  TRANSFER, false, false",
            "LOAN_PAYMENT,   -950, EXPENSE,  true,  true",
            "LOAN_PAYMENT,   950,  TRANSFER, false, false",
            "ONE_TIME,       -4500, EXPENSE, true,  false",
            "ONE_TIME,       2000, INCOME,   true,  false",
            "FEE,            -25,  EXPENSE,  true,  true",
            "FEE,            25,   INCOME,   true,  true",
            "INTEREST,       12,   INCOME,   true,  true",
            "INTEREST,       -8,   EXPENSE,  true,  true",
    })
    void classifiesFinalTransactions(final TransactionKind kind, final BigDecimal amount,
            final FlowType flowType, final boolean includedInReports,
            final boolean includedInBudget) {
        assertThat(FinancialClassification.classify(transaction(kind, amount, false)))
                .isEqualTo(new Classification(flowType, includedInReports, includedInBudget));
    }

    @ParameterizedTest
    @EnumSource(TransactionKind.class)
    void excludedTransactionsKeepFlowTypeButAreNotCounted(final TransactionKind kind) {
        final Classification classification = FinancialClassification.classify(
                transaction(kind, new BigDecimal("-10"), true));

        assertThat(classification.flowType()).isNotEqualTo(FlowType.NONE);
        assertThat(classification.includedInReports()).isFalse();
        assertThat(classification.includedInBudget()).isFalse();
    }

    @ParameterizedTest
    @EnumSource(value = TransactionStatus.class, names = "FINAL", mode = EnumSource.Mode.EXCLUDE)
    void nonFinalEntriesDoNotCount(final TransactionStatus status) {
        final Transaction transaction =
                transaction(TransactionKind.STANDARD, new BigDecimal("-10"), false);
        transaction.setStatus(status);

        assertThat(FinancialClassification.classify(transaction)).isEqualTo(Classification.NONE);
    }

    @Test
    void valuationsAreNeitherIncomeNorExpense() {
        final Valuation valuation = new Valuation();
        valuation.setStatus(TransactionStatus.FINAL);
        valuation.setAmount(new BigDecimal("300000"));

        assertThat(FinancialClassification.classify(valuation))
                .isEqualTo(new Classification(FlowType.VALUATION, false, false));
    }

    @Test
    void tradesAreNeitherIncomeNorExpense() {
        final Trade trade = new Trade();
        trade.setStatus(TransactionStatus.FINAL);
        trade.setAmount(new BigDecimal("-5000"));

        assertThat(FinancialClassification.classify(trade))
                .isEqualTo(new Classification(FlowType.TRADE, false, false));
    }

    @Test
    void dividendsAreIncome() {
        final Trade dividend = new Trade();
        dividend.setType(TradeType.DIVIDEND);
        dividend.setStatus(TransactionStatus.FINAL);
        dividend.setAmount(new BigDecimal("42"));

        assertThat(FinancialClassification.classify(dividend))
                .isEqualTo(new Classification(FlowType.INCOME, true, true));

        dividend.setExcluded(true);
        assertThat(FinancialClassification.classify(dividend))
                .isEqualTo(new Classification(FlowType.INCOME, false, false));
    }

    private static Transaction transaction(final TransactionKind kind, final BigDecimal amount,
            final boolean excluded) {
        final Transaction transaction = new Transaction();
        transaction.setStatus(TransactionStatus.FINAL);
        transaction.setKind(kind);
        transaction.setAmount(amount);
        transaction.setExcluded(excluded);
        return transaction;
    }
}
