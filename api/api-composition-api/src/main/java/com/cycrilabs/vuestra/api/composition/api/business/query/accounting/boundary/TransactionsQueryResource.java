package com.cycrilabs.vuestra.api.composition.api.business.query.accounting.boundary;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface TransactionsQueryResource {
    @GET
    ListDTO<TransactionDTO> read(@BeanParam @Valid final TransactionsFilterParamDTO filterParams);
}
