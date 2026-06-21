package com.cycrilabs.vuestra.nexus.client.rest.accounting.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.nexus.api.accounting.entity.ChatRequestDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccountingResource {
    @POST
    String chat(@Valid @NotNull final ChatRequestDTO request);
}
