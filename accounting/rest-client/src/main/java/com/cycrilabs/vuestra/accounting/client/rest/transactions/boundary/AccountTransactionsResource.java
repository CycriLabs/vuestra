package com.cycrilabs.vuestra.accounting.client.rest.transactions.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.client.rest.shared.entity.DataFilterParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.entity.TransactionsFilterParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccountTransactionsResource {
    @POST
    TransactionDTO create(@PathParam("accountId") final UUID accountId,
            @NotNull @Valid final CreateTransactionDTO payload);

    @GET
    ListDTO<TransactionDTO> readAll(@PathParam("accountId") final UUID accountId,
            @BeanParam @Valid final TransactionsFilterParamDTO filterParams);

    @POST
    @Path("bulk")
    Response createBulk(@PathParam("accountId") final UUID accountId,
            @NotEmpty final List<@Valid CreateTransactionDTO> payload);

    @GET
    @Path("data")
    ListDTO<DataPointDTO> readData(@PathParam("accountId") final UUID accountId,
            @BeanParam @Valid final DataFilterParamDTO filterParams);
}
