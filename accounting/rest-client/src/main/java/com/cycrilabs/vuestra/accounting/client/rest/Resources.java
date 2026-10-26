package com.cycrilabs.vuestra.accounting.client.rest;

import jakarta.ws.rs.Path;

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

@Path("/")
public interface Resources {
    @Path("accounts")
    AccountsResource accounts();

    @Path("accounts/{accountId}/balances")
    AccountBalancesResource accountBalances();

    @Path("accounts/{accountId}/valuations")
    AccountValuationsResource accountValuations();

    @Path("accounts/{accountId}/transactions")
    AccountTransactionsResource accountTransactions();

    @Path("transactions")
    TransactionsResource transactions();

    @Path("transactions/{transactionId}/tags")
    TransactionTagsResource transactionTags();

    @Path("transfers")
    TransfersResource transfers();

    @Path("budgets")
    BudgetsResource budgets();

    @Path("categories")
    CategoriesResource categories();

    @Path("institutions")
    InstitutionsResource institutions();

    @Path("merchants")
    MerchantsResource merchants();

    @Path("exchange-rates")
    ExchangeRatesResource exchangeRates();

    @Path("reports")
    ReportsResource reports();

    @Path("securities")
    SecuritiesResource securities();

    @Path("watchlist")
    WatchlistResource watchlist();

    @Path("dividends")
    DividendsResource dividends();

    @Path("earnings")
    EarningsResource earnings();

    @Path("market-data")
    MarketDataResource marketData();

    @Path("accounts/{accountId}/investments")
    AccountTradesResource accountTrades();

    @Path("rules")
    RulesResource rules();

    @Path("tags")
    TagsResource tags();

    @Path("entries/{entryId}/tags")
    EntryTagsResource entryTags();
}
