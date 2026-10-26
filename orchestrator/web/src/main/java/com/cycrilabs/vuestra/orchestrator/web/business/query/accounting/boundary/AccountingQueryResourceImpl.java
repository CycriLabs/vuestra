package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.EntryTagsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.RulesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.AccountInvestmentsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.MarketDataQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.SecuritiesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.BudgetsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.ReportsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.ExchangeRatesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.AccountValuationsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.AccountBalancesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.AccountTransactionsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.AccountingQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.AccountsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.CategoriesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.InstitutionsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.MerchantsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.TagsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.TransactionsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.TransfersQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.DividendsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.EarningsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.WatchlistQueryResource;

@RequiredArgsConstructor
@RequestScoped
public class AccountingQueryResourceImpl implements AccountingQueryResource {
    private final RulesQueryResource rulesResource;
    private final SecuritiesQueryResource securitiesResource;
    private final MarketDataQueryResource marketDataResource;
    private final AccountInvestmentsQueryResource accountInvestmentsResource;
    private final BudgetsQueryResource budgetsResource;
    private final ExchangeRatesQueryResource exchangeRatesResource;
    private final ReportsQueryResource reportsResource;
    private final AccountValuationsQueryResource accountValuationsResource;
    private final TransfersQueryResource transfersResource;
    private final AccountsQueryResource accountsResource;
    private final AccountBalancesQueryResource accountBalancesResource;
    private final AccountTransactionsQueryResource accountTransactionsResource;
    private final TransactionsQueryResource transactionsResource;
    private final CategoriesQueryResource categoriesResource;
    private final InstitutionsQueryResource institutionsResource;
    private final MerchantsQueryResource merchantsResource;
    private final TagsQueryResource tagsResource;
    private final EntryTagsQueryResource entryTagsResource;
    private final WatchlistQueryResource watchlistResource;
    private final DividendsQueryResource dividendsResource;
    private final EarningsQueryResource earningsResource;

    @Override
    public AccountsQueryResource accounts() {
        return accountsResource;
    }

    @Override
    public AccountBalancesQueryResource accountBalances() {
        return accountBalancesResource;
    }

    @Override
    public AccountTransactionsQueryResource accountTransactions() {
        return accountTransactionsResource;
    }

    @Override
    public TransactionsQueryResource transactions() {
        return transactionsResource;
    }

    @Override
    public CategoriesQueryResource categories() {
        return categoriesResource;
    }

    @Override
    public InstitutionsQueryResource institutions() {
        return institutionsResource;
    }

    @Override
    public MerchantsQueryResource merchants() {
        return merchantsResource;
    }

    @Override
    public TagsQueryResource tags() {
        return tagsResource;
    }

    @Override
    public TransfersQueryResource transfers() {
        return transfersResource;
    }

    @Override
    public AccountValuationsQueryResource accountValuations() {
        return accountValuationsResource;
    }

    @Override
    public ExchangeRatesQueryResource exchangeRates() {
        return exchangeRatesResource;
    }

    @Override
    public ReportsQueryResource reports() {
        return reportsResource;
    }

    @Override
    public BudgetsQueryResource budgets() {
        return budgetsResource;
    }

    @Override
    public SecuritiesQueryResource securities() {
        return securitiesResource;
    }

    @Override
    public MarketDataQueryResource marketData() {
        return marketDataResource;
    }

    @Override
    public AccountInvestmentsQueryResource accountInvestments() {
        return accountInvestmentsResource;
    }

    @Override
    public RulesQueryResource rules() {
        return rulesResource;
    }

    @Override
    public EntryTagsQueryResource entryTags() {
        return entryTagsResource;
    }

    @Override
    public WatchlistQueryResource watchlist() {
        return watchlistResource;
    }

    @Override
    public DividendsQueryResource dividends() {
        return dividendsResource;
    }

    @Override
    public EarningsQueryResource earnings() {
        return earningsResource;
    }
}
