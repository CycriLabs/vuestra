package com.cycrilabs.vuestra.accounting.core.reporting.control;

import java.math.BigDecimal;

import com.cycrilabs.vuestra.accounting.api.shared.entity.MoneyDirection;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.core.entries.entity.Entry;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Trade;
import com.cycrilabs.vuestra.accounting.core.reporting.entity.Classification;
import com.cycrilabs.vuestra.accounting.core.reporting.entity.FlowType;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.valuations.entity.Valuation;

/**
 * Single place that decides how an entry counts in reports and budgets. Reports, budgets and
 * dashboards must use this class instead of interpreting amounts or kinds themselves.
 * <ul>
 *     <li>Only {@link TransactionStatus#FINAL final} entries count at all.</li>
 *     <li>Valuations change the net worth, but are neither income nor expense.</li>
 *     <li>Trades exchange cash for securities; they are neither income nor expense. Dividends
 *     are income included in budgets.</li>
 *     <li>{@link TransactionKind#FUNDS_MOVEMENT} and {@link TransactionKind#CC_PAYMENT} are
 *     transfers, so that moving money or paying a credit card bill does not count twice.</li>
 *     <li>{@link TransactionKind#LOAN_PAYMENT} outflows are expenses included in budgets.</li>
 *     <li>{@link TransactionKind#ONE_TIME} transactions are income or expense, but are not
 *     included in budgets.</li>
 *     <li>{@link TransactionKind#STANDARD}, {@link TransactionKind#FEE} and
 *     {@link TransactionKind#INTEREST} transactions are income (inflow) or expense (outflow) and
 *     are included in budgets.</li>
 *     <li>{@link Entry#isExcluded() Excluded} entries keep their flow type, but are neither
 *     included in reports nor in budgets.</li>
 * </ul>
 * The direction follows {@link MoneyDirection}.
 */
public final class FinancialClassification {
    private FinancialClassification() {
    }

    /**
     * Classifies the given entry.
     *
     * @param entry the entry to classify
     * @return the classification of the entry
     */
    public static Classification classify(final Entry entry) {
        if (entry.getStatus() != TransactionStatus.FINAL) {
            return Classification.NONE;
        }
        return switch (entry) {
            case final Transaction transaction -> classifyTransaction(transaction.getKind(),
                    transaction.getAmount(), transaction.isExcluded());
            case final Valuation ignored -> new Classification(FlowType.VALUATION, false, false);
            case final Trade trade when trade.isDividend() ->
                    new Classification(FlowType.INCOME, !trade.isExcluded(), !trade.isExcluded());
            case final Trade ignored -> new Classification(FlowType.TRADE, false, false);
            default -> throw new IllegalArgumentException(
                    "Unsupported entry type: " + entry.getClass().getName());
        };
    }

    /**
     * Classifies a final transaction.
     *
     * @param kind the kind of the transaction
     * @param amount the signed amount of the transaction
     * @param excluded whether the transaction is excluded from reports and budgets
     * @return the classification of the transaction
     */
    public static Classification classifyTransaction(final TransactionKind kind,
            final BigDecimal amount, final boolean excluded) {
        final FlowType flowType = flowType(kind, amount);
        final boolean counted = !excluded && flowType != FlowType.TRANSFER;
        final boolean budgeted = counted && kind != TransactionKind.ONE_TIME;
        return new Classification(flowType, counted, budgeted);
    }

    private static FlowType flowType(final TransactionKind kind, final BigDecimal amount) {
        final FlowType byDirection =
                MoneyDirection.isOutflow(amount) ? FlowType.EXPENSE : FlowType.INCOME;
        return switch (kind) {
            case STANDARD, ONE_TIME, FEE, INTEREST -> byDirection;
            case FUNDS_MOVEMENT, CC_PAYMENT -> FlowType.TRANSFER;
            // only the outflow leg of a loan payment is an expense
            case LOAN_PAYMENT -> MoneyDirection.isOutflow(amount)
                                 ? FlowType.EXPENSE
                                 : FlowType.TRANSFER;
        };
    }
}
