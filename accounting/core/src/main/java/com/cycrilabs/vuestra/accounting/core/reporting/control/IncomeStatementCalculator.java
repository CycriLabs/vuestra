package com.cycrilabs.vuestra.accounting.core.reporting.control;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.core.reporting.entity.FlowType;

/**
 * Sums income and expenses by category, merchant, account and tag. The entries must already be
 * filtered by their classification and converted into the currency of the report. All totals are
 * positive: income is the sum of the income amounts, expense the sum of the (negated) expense
 * amounts.
 */
public final class IncomeStatementCalculator {
    private IncomeStatementCalculator() {
    }

    /**
     * Part of an entry assigned to a category, e.g. an item of a split transaction.
     *
     * @param categoryId the category or {@code null} if uncategorized
     * @param amount the signed amount in the currency of the report
     */
    public record CategoryAmount(UUID categoryId, BigDecimal amount) {
    }

    /**
     * An income or expense entry.
     *
     * @param flowType {@link FlowType#INCOME} or {@link FlowType#EXPENSE}
     * @param amount the signed amount in the currency of the report
     * @param categories the amount split by category; the amounts sum up to {@link #amount}
     */
    public record StatementEntry(FlowType flowType, BigDecimal amount, UUID accountId,
                                 UUID merchantId, Set<UUID> tagIds,
                                 List<CategoryAmount> categories) {
    }

    /**
     * Positive income and expense totals.
     */
    public record Totals(BigDecimal income, BigDecimal expense) {
        public static final Totals ZERO = new Totals(BigDecimal.ZERO, BigDecimal.ZERO);

        public Totals plus(final Totals other) {
            return new Totals(income.add(other.income), expense.add(other.expense));
        }

        public BigDecimal net() {
            return income.subtract(expense);
        }
    }

    /**
     * The totals; the maps use {@code null} as key for entries without category, merchant etc.
     */
    public record Result(Totals total, Map<UUID, Totals> categories, Map<UUID, Totals> merchants,
                         Map<UUID, Totals> accounts, Map<UUID, Totals> tags) {
    }

    public static Result calculate(final List<StatementEntry> entries) {
        Totals total = Totals.ZERO;
        final Map<UUID, Totals> categories = new LinkedHashMap<>();
        final Map<UUID, Totals> merchants = new LinkedHashMap<>();
        final Map<UUID, Totals> accounts = new LinkedHashMap<>();
        final Map<UUID, Totals> tags = new LinkedHashMap<>();
        for (final StatementEntry entry : entries) {
            final Totals totals = totals(entry.flowType(), entry.amount());
            total = total.plus(totals);
            merchants.merge(entry.merchantId(), totals, Totals::plus);
            accounts.merge(entry.accountId(), totals, Totals::plus);
            entry.tagIds().forEach(tagId -> tags.merge(tagId, totals, Totals::plus));
            entry.categories().forEach(category -> categories.merge(category.categoryId(),
                    totals(entry.flowType(), category.amount()), Totals::plus));
        }
        return new Result(total, categories, merchants, accounts, tags);
    }

    private static Totals totals(final FlowType flowType, final BigDecimal amount) {
        return switch (flowType) {
            case INCOME -> new Totals(amount, BigDecimal.ZERO);
            case EXPENSE -> new Totals(BigDecimal.ZERO, amount.negate());
            default -> throw new IllegalArgumentException(
                    "Only income and expenses can be part of an income statement: " + flowType);
        };
    }
}
