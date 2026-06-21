package com.cycrilabs.vuestra.accounting.api;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.accounting.api.accounts.boundary.AccountBalancesResource;
import com.cycrilabs.vuestra.accounting.api.accounts.boundary.AccountsResource;
import com.cycrilabs.vuestra.accounting.api.categories.boundary.CategoriesResource;
import com.cycrilabs.vuestra.accounting.api.institutions.boundary.InstitutionsResource;
import com.cycrilabs.vuestra.accounting.api.merchants.boundary.MerchantsResource;
import com.cycrilabs.vuestra.accounting.api.tags.boundary.TagsResource;
import com.cycrilabs.vuestra.accounting.api.transactions.boundary.AccountTransactionsResource;
import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionTagsResource;
import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsResource;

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

    @Path("categories")
    CategoriesResource categories();

    @Path("institutions")
    InstitutionsResource institutions();

    @Path("merchants")
    MerchantsResource merchants();

    @Path("tags")
    TagsResource tags();
}
