package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary;

import jakarta.ws.rs.Path;

public interface AccountingCommandResource {
    @Path("accounts")
    AccountsCommandResource accounts();

    @Path("accounts/{accountId}/transactions")
    AccountTransactionsCommandResource accountTransactions();

    @Path("categories")
    CategoriesCommandResource categories();

    @Path("institutions")
    InstitutionsCommandResource institutions();

    @Path("merchants")
    MerchantsCommandResource merchants();

    @Path("accounts/{accountId}/valuations")
    AccountValuationsCommandResource accountValuations();

    @Path("exchange-rates")
    ExchangeRatesCommandResource exchangeRates();

    @Path("budgets")
    BudgetsCommandResource budgets();

    @Path("securities")
    SecuritiesCommandResource securities();

    @Path("accounts/{accountId}/trades")
    AccountTradesCommandResource accountTrades();

    @Path("rules")
    RulesCommandResource rules();

    @Path("transfers")
    TransfersCommandResource transfers();

    @Path("tags")
    TagsCommandResource tags();

    @Path("entries/{entryId}/tags")
    EntryTagsCommandResource entryTags();

    @Path("watchlist")
    WatchlistCommandResource watchlist();

    @Path("dividends")
    DividendsCommandResource dividends();

    @Path("earnings")
    EarningsCommandResource earnings();
}
