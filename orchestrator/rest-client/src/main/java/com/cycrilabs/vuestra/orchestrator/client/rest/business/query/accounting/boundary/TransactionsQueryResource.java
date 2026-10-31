package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionTotalsDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.entity.TransactionsFilterParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface TransactionsQueryResource {
    @GET
    ListDTO<TransactionDTO> read(@BeanParam @Valid final TransactionsFilterParamDTO filterParams);

    /**
     * Debit and credit of all transactions matching the filter in the reporting currency; paging
     * and sorting are ignored.
     */
    @GET
    @Path("totals")
    TransactionTotalsDTO totals(@BeanParam @Valid final TransactionsFilterParamDTO filterParams);
}
