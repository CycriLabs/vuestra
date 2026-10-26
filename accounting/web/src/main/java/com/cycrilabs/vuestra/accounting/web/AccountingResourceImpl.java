package com.cycrilabs.vuestra.accounting.web;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.client.rest.Resources;
import com.cycrilabs.vuestra.accounting.client.rest.accounts.boundary.AccountBalancesResource;
import com.cycrilabs.vuestra.accounting.client.rest.accounts.boundary.AccountsResource;
import com.cycrilabs.vuestra.accounting.client.rest.budgets.boundary.BudgetsResource;
import com.cycrilabs.vuestra.accounting.client.rest.categories.boundary.CategoriesResource;
import com.cycrilabs.vuestra.accounting.client.rest.dividends.boundary.DividendsResource;
import com.cycrilabs.vuestra.accounting.client.rest.earnings.boundary.EarningsResource;
import com.cycrilabs.vuestra.accounting.client.rest.exchangerates.boundary.ExchangeRatesResource;
import com.cycrilabs.vuestra.accounting.client.rest.institutions.boundary.InstitutionsResource;
import com.cycrilabs.vuestra.accounting.client.rest.investments.boundary.AccountTradesResource;
import com.cycrilabs.vuestra.accounting.client.rest.investments.boundary.SecuritiesResource;
import com.cycrilabs.vuestra.accounting.client.rest.marketdata.boundary.MarketDataResource;
import com.cycrilabs.vuestra.accounting.client.rest.merchants.boundary.MerchantsResource;
import com.cycrilabs.vuestra.accounting.client.rest.reports.boundary.ReportsResource;
import com.cycrilabs.vuestra.accounting.client.rest.rules.boundary.RulesResource;
import com.cycrilabs.vuestra.accounting.client.rest.tags.boundary.EntryTagsResource;
import com.cycrilabs.vuestra.accounting.client.rest.tags.boundary.TagsResource;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.boundary.AccountTransactionsResource;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.boundary.TransactionTagsResource;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.boundary.TransactionsResource;
import com.cycrilabs.vuestra.accounting.client.rest.transfers.boundary.TransfersResource;
import com.cycrilabs.vuestra.accounting.client.rest.valuations.boundary.AccountValuationsResource;
import com.cycrilabs.vuestra.accounting.client.rest.watchlist.boundary.WatchlistResource;

@RequiredArgsConstructor
@RequestScoped
public class AccountingResourceImpl implements Resources {
    private final AccountsResource accountsResource;
    private final AccountBalancesResource accountBalancesResource;
    private final AccountTransactionsResource accountTransactionsResource;
    private final TransactionsResource transactionsResource;
    private final TransactionTagsResource transactionTagsResource;
    private final TransfersResource transfersResource;
    private final AccountValuationsResource accountValuationsResource;
    private final ExchangeRatesResource exchangeRatesResource;
    private final ReportsResource reportsResource;
    private final BudgetsResource budgetsResource;
    private final SecuritiesResource securitiesResource;
    private final WatchlistResource watchlistResource;
    private final DividendsResource dividendsResource;
    private final EarningsResource earningsResource;
    private final MarketDataResource marketDataResource;
    private final AccountTradesResource accountTradesResource;
    private final RulesResource rulesResource;
    private final CategoriesResource categoriesResource;
    private final InstitutionsResource institutionsResource;
    private final MerchantsResource merchantsResource;
    private final TagsResource tagsResource;
    private final EntryTagsResource entryTagsResource;

    @Override
    public AccountsResource accounts() {
        return accountsResource;
    }

    @Override
    public AccountBalancesResource accountBalances() {
        return accountBalancesResource;
    }

    @Override
    public AccountTransactionsResource accountTransactions() {
        return accountTransactionsResource;
    }

    @Override
    public TransactionsResource transactions() {
        return transactionsResource;
    }

    @Override
    public TransactionTagsResource transactionTags() {
        return transactionTagsResource;
    }

    @Override
    public CategoriesResource categories() {
        return categoriesResource;
    }

    @Override
    public InstitutionsResource institutions() {
        return institutionsResource;
    }

    @Override
    public MerchantsResource merchants() {
        return merchantsResource;
    }

    @Override
    public TagsResource tags() {
        return tagsResource;
    }

    @Override
    public TransfersResource transfers() {
        return transfersResource;
    }

    @Override
    public AccountValuationsResource accountValuations() {
        return accountValuationsResource;
    }

    @Override
    public ExchangeRatesResource exchangeRates() {
        return exchangeRatesResource;
    }

    @Override
    public ReportsResource reports() {
        return reportsResource;
    }

    @Override
    public BudgetsResource budgets() {
        return budgetsResource;
    }

    @Override
    public SecuritiesResource securities() {
        return securitiesResource;
    }

    @Override
    public WatchlistResource watchlist() {
        return watchlistResource;
    }

    @Override
    public DividendsResource dividends() {
        return dividendsResource;
    }

    @Override
    public EarningsResource earnings() {
        return earningsResource;
    }

    @Override
    public MarketDataResource marketData() {
        return marketDataResource;
    }

    @Override
    public AccountTradesResource accountTrades() {
        return accountTradesResource;
    }

    @Override
    public RulesResource rules() {
        return rulesResource;
    }

    @Override
    public EntryTagsResource entryTags() {
        return entryTagsResource;
    }
}
