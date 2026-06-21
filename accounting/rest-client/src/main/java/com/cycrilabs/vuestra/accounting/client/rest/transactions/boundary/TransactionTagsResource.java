package com.cycrilabs.vuestra.accounting.client.rest.transactions.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.AddTagDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface TransactionTagsResource {
    @GET
    ListDTO<TagDTO> readAll(@PathParam("transactionId") final UUID transactionId);

    @POST
    void addTag(@PathParam("transactionId") final UUID transactionId,
            @NotNull @Valid final AddTagDTO payload);
}
