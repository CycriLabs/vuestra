package com.cycrilabs.vuestra.accounting.client.rest;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.accounting.client.rest.accounts.boundary.AccountBalancesResource;
import com.cycrilabs.vuestra.accounting.client.rest.accounts.boundary.AccountsResource;
import com.cycrilabs.vuestra.accounting.client.rest.categories.boundary.CategoriesResource;
import com.cycrilabs.vuestra.accounting.client.rest.institutions.boundary.InstitutionsResource;
import com.cycrilabs.vuestra.accounting.client.rest.merchants.boundary.MerchantsResource;
import com.cycrilabs.vuestra.accounting.client.rest.tags.boundary.TagsResource;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.boundary.AccountTransactionsResource;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.boundary.TransactionTagsResource;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.boundary.TransactionsResource;
import com.cycrilabs.vuestra.accounting.client.rest.transfers.boundary.TransfersResource;

@Path("/")
public interface Resources {
    @Path("accounts")
    AccountsResource accounts();

    @Path("accounts/{accountId}/balances")
    AccountBalancesResource accountBalances();

    @Path("accounts/{accountId}/transactions")
    AccountTransactionsResource accountTransactions();

    @Path("transactions")
    TransactionsResource transactions();

    @Path("transactions/{transactionId}/tags")
    TransactionTagsResource transactionTags();

    @Path("transfers")
    TransfersResource transfers();

    @Path("categories")
    CategoriesResource categories();

    @Path("institutions")
    InstitutionsResource institutions();

    @Path("merchants")
    MerchantsResource merchants();

    @Path("tags")
    TagsResource tags();
}
