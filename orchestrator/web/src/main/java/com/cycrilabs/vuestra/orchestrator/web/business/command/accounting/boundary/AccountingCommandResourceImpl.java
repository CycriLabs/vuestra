package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.EntryTagsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.RulesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.AccountTradesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.SecuritiesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.BudgetsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.ExchangeRatesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.AccountValuationsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.AccountTransactionsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.AccountingCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.AccountsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.CategoriesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.InstitutionsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.MerchantsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.TagsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.TransfersCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.DividendsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.EarningsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.WatchlistCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class AccountingCommandResourceImpl implements AccountingCommandResource {
    private final RulesCommandResource rulesResource;
    private final SecuritiesCommandResource securitiesResource;
    private final AccountTradesCommandResource accountTradesResource;
    private final BudgetsCommandResource budgetsResource;
    private final ExchangeRatesCommandResource exchangeRatesResource;
    private final AccountValuationsCommandResource accountValuationsResource;
    private final TransfersCommandResource transfersResource;
    private final AccountsCommandResource accountsResource;
    private final AccountTransactionsCommandResource accountTransactionsResource;
    private final CategoriesCommandResource categoriesCommandResource;
    private final InstitutionsCommandResource institutionsCommandResource;
    private final MerchantsCommandResource merchantsCommandResource;
    private final TagsCommandResource tagsCommandResource;
    private final EntryTagsCommandResource entryTagsResource;
    private final WatchlistCommandResource watchlistResource;
    private final DividendsCommandResource dividendsResource;
    private final EarningsCommandResource earningsResource;

    @Override
    public AccountsCommandResource accounts() {
        return accountsResource;
    }

    @Override
    public AccountTransactionsCommandResource accountTransactions() {
        return accountTransactionsResource;
    }

    @Override
    public CategoriesCommandResource categories() {
        return categoriesCommandResource;
    }

    @Override
    public InstitutionsCommandResource institutions() {
        return institutionsCommandResource;
    }

    @Override
    public MerchantsCommandResource merchants() {
        return merchantsCommandResource;
    }

    @Override
    public TagsCommandResource tags() {
        return tagsCommandResource;
    }

    @Override
    public TransfersCommandResource transfers() {
        return transfersResource;
    }

    @Override
    public AccountValuationsCommandResource accountValuations() {
        return accountValuationsResource;
    }

    @Override
    public ExchangeRatesCommandResource exchangeRates() {
        return exchangeRatesResource;
    }

    @Override
    public BudgetsCommandResource budgets() {
        return budgetsResource;
    }

    @Override
    public SecuritiesCommandResource securities() {
        return securitiesResource;
    }

    @Override
    public AccountTradesCommandResource accountTrades() {
        return accountTradesResource;
    }

    @Override
    public RulesCommandResource rules() {
        return rulesResource;
    }

    @Override
    public EntryTagsCommandResource entryTags() {
        return entryTagsResource;
    }

    @Override
    public WatchlistCommandResource watchlist() {
        return watchlistResource;
    }

    @Override
    public DividendsCommandResource dividends() {
        return dividendsResource;
    }

    @Override
    public EarningsCommandResource earnings() {
        return earningsResource;
    }
}
