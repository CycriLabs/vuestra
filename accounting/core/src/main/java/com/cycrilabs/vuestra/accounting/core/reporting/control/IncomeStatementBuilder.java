package com.cycrilabs.vuestra.accounting.core.reporting.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.core.entries.entity.Entry;
import com.cycrilabs.vuestra.accounting.core.exchangerates.boundary.ExchangeRatesRepository;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Trade;
import com.cycrilabs.vuestra.accounting.core.reporting.boundary.ReportsRepository;
import com.cycrilabs.vuestra.accounting.core.reporting.control.IncomeStatementCalculator.CategoryAmount;
import com.cycrilabs.vuestra.accounting.core.reporting.control.IncomeStatementCalculator.Result;
import com.cycrilabs.vuestra.accounting.core.reporting.control.IncomeStatementCalculator.StatementEntry;
import com.cycrilabs.vuestra.accounting.core.reporting.entity.Classification;
import com.cycrilabs.vuestra.accounting.core.reporting.entity.FlowType;
import com.cycrilabs.vuestra.accounting.core.tags.entity.TaggableType;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.TransactionItem;

/**
 * Single aggregation of income and expenses from the ledger, used by reports and budgets. Which
 * transactions count is decided by the {@link FinancialClassification} only.
 */
@RequiredArgsConstructor
@RequestScoped
public class IncomeStatementBuilder {
    private final ReportsRepository repository;
    private final ExchangeRatesRepository exchangeRatesRepository;

    /**
     * Sums the income and expenses of the accounts in the period.
     *
     * @param accountIds the accounts to count
     * @param start the first day of the period
     * @param end the last day of the period
     * @param currency the currency of the result
     * @param counted which classifications count, e.g.
     *                {@link Classification#includedInReports()} or
     *                {@link Classification#includedInBudget()}
     */
    public Result build(final Collection<UUID> accountIds, final LocalDate start,
            final LocalDate end, final String currency,
            final Predicate<Classification> counted) {
        final CurrencyConverter converter = exchangeRatesRepository.loadConverter();
        final List<Transaction> transactions = new ArrayList<>();
        for (final Transaction transaction : repository.findFinalTransactions(accountIds, start,
                end)) {
            if (counted.test(FinancialClassification.classify(transaction))) {
                transactions.add(transaction);
            }
        }
        final Map<UUID, Set<UUID>> tags = repository.findTags(
                transactions.stream().map(Transaction::getId).toList(),
                TaggableType.TRANSACTION);

        final List<StatementEntry> entries = new ArrayList<>(transactions.stream()
                .map(transaction -> toEntry(transaction, converter, currency,
                        tags.getOrDefault(transaction.getId(), Set.of())))
                .toList());
        entries.addAll(dividends(accountIds, start, end, currency, counted, converter));
        return IncomeStatementCalculator.calculate(entries);
    }

    /**
     * Dividends are uncategorized income of their investment account.
     */
    private List<StatementEntry> dividends(final Collection<UUID> accountIds,
            final LocalDate start, final LocalDate end, final String currency,
            final Predicate<Classification> counted, final CurrencyConverter converter) {
        final List<Trade> dividends = repository.findFinalDividends(accountIds, start, end)
                .stream()
                .filter(dividend -> counted.test(FinancialClassification.classify(dividend)))
                .toList();
        final Map<UUID, Set<UUID>> tags = repository.findTags(
                dividends.stream().map(Trade::getId).toList(), TaggableType.TRADE);
        return dividends.stream()
                .map(dividend -> {
                    final BigDecimal amount =
                            convert(dividend.getAmount(), dividend, converter, currency);
                    return new StatementEntry(FlowType.INCOME, amount, dividend.getAccountId(),
                            null, tags.getOrDefault(dividend.getId(), Set.of()),
                            List.of(new CategoryAmount(null, amount)));
                })
                .toList();
    }

    private static StatementEntry toEntry(final Transaction transaction,
            final CurrencyConverter converter, final String currency, final Set<UUID> tagIds) {
        final UUID transactionCategory =
                transaction.getCategory() == null ? null : transaction.getCategory().getId();
        final List<CategoryAmount> categories = transaction.getItems().isEmpty()
                ? List.of(new CategoryAmount(transactionCategory,
                convert(transaction.getAmount(), transaction, converter, currency)))
                : transaction.getItems().stream()
                        .map(item -> new CategoryAmount(
                                categoryOf(item, transactionCategory),
                                convert(item.getAmount(), transaction, converter, currency)))
                        .toList();
        return new StatementEntry(
                FinancialClassification.classify(transaction).flowType(),
                convert(transaction.getAmount(), transaction, converter, currency),
                transaction.getAccountId(),
                transaction.getMerchant() == null ? null : transaction.getMerchant().getId(),
                tagIds,
                categories);
    }

    /**
     * Items without category belong to the category of their transaction.
     */
    private static UUID categoryOf(final TransactionItem item, final UUID transactionCategory) {
        return item.getCategory() == null ? transactionCategory : item.getCategory().getId();
    }

    private static BigDecimal convert(final BigDecimal amount, final Entry entry,
            final CurrencyConverter converter, final String currency) {
        return converter.convert(amount, entry.getCurrency(), currency, entry.getDate());
    }
}
