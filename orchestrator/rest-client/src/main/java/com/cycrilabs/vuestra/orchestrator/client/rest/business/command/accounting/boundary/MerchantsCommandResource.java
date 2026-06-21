package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.merchants.entity.CreateMerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.MerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.UpdateMerchantDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface MerchantsCommandResource {
    @POST
    ProcessResponseDTO<MerchantDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateMerchantDTO> payload);

    @PATCH
    @Path("{id}")
    ProcessResponseDTO<Void> update(@PathParam("id") final UUID id,
            final @NotNull @Valid ProcessRequestDTO<UpdateMerchantDTO> payload);
}
