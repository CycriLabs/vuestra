package com.cycrilabs.vuestra.accounting.client.rest.transactions.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionTotalsDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.entity.TransactionsFilterParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface TransactionsResource {
    @GET
    ListDTO<TransactionDTO> readAll(
            @BeanParam @Valid final TransactionsFilterParamDTO filterParams);

    /**
     * Debit and credit of all transactions matching the filter in the reporting currency; paging
     * and sorting are ignored.
     */
    @GET
    @Path("totals")
    TransactionTotalsDTO totals(@BeanParam @Valid final TransactionsFilterParamDTO filterParams);

    @GET
    @Path("{id}")
    TransactionDTO read(@PathParam("id") final UUID id);

    @POST
    @Path("{id}/apply")
    Response apply(@PathParam("id") final UUID id,
            @BeanParam final ExecutionParamDTO executionParams);

    @PATCH
    @Path("{id}")
    Response update(@PathParam("id") final UUID id, @NotNull final UpdateTransactionDTO payload);
}
