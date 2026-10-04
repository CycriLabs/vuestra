package com.cycrilabs.vuestra.accounting.client.rest.transfers.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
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

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransferTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.ConfirmTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.LinkTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.MatchTransfersDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transfers.entity.TransfersFilterParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface TransfersResource {
    @POST
    TransferDTO create(@NotNull @Valid final TransferTransactionDTO payload);

    @POST
    @Path("link")
    TransferDTO link(@NotNull @Valid final LinkTransferDTO payload);

    @POST
    @Path("match")
    ListDTO<TransferDTO> match(final MatchTransfersDTO payload);

    @POST
    @Path("{id}/confirm")
    Response confirm(@PathParam("id") final UUID id, final ConfirmTransferDTO payload);

    @POST
    @Path("{id}/reject")
    Response reject(@PathParam("id") final UUID id);

    @GET
    ListDTO<TransferDTO> read(@BeanParam @Valid final TransfersFilterParamDTO filterParams);

    @GET
    @Path("{id}")
    TransferDTO read(@PathParam("id") final UUID id);
}
