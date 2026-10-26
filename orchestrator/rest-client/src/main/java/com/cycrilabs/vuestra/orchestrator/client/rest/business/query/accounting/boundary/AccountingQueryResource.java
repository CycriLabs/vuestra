package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccountingQueryResource {
    @Path("accounts")
    AccountsQueryResource accounts();

    @Path("accounts/{accountId}/balances")
    AccountBalancesQueryResource accountBalances();

    @Path("accounts/{accountId}/transactions")
    AccountTransactionsQueryResource accountTransactions();

    @Path("transactions")
    TransactionsQueryResource transactions();

    @Path("categories")
    CategoriesQueryResource categories();

    @Path("institutions")
    InstitutionsQueryResource institutions();

    @Path("merchants")
    MerchantsQueryResource merchants();

    @Path("accounts/{accountId}/valuations")
    AccountValuationsQueryResource accountValuations();

    @Path("exchange-rates")
    ExchangeRatesQueryResource exchangeRates();

    @Path("reports")
    ReportsQueryResource reports();

    @Path("budgets")
    BudgetsQueryResource budgets();

    @Path("securities")
    SecuritiesQueryResource securities();

    @Path("market-data")
    MarketDataQueryResource marketData();

    @Path("accounts/{accountId}/investments")
    AccountInvestmentsQueryResource accountInvestments();

    @Path("rules")
    RulesQueryResource rules();

    @Path("transfers")
    TransfersQueryResource transfers();

    @Path("tags")
    TagsQueryResource tags();

    @Path("entries/{entryId}/tags")
    EntryTagsQueryResource entryTags();

    @Path("watchlist")
    WatchlistQueryResource watchlist();

    @Path("dividends")
    DividendsQueryResource dividends();

    @Path("earnings")
    EarningsQueryResource earnings();
}
