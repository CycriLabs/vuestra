package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.UpdateAccountDTO;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccountsCommandResource {
    @POST
    ProcessResponseDTO<AccountDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateAccountDTO> payload);

    @PATCH
    @Path("{id}")
    ProcessResponseDTO<Void> update(@PathParam("id") final UUID id,
            final @NotNull @Valid ProcessRequestDTO<UpdateAccountDTO> payload);

    /**
     * Replace visibility and entries of an account; 403 without the permission {@code MANAGE}.
     */
    @PUT
    @Path("{id}/access")
    AccessDTO updateAccess(@PathParam("id") final UUID id,
            @NotNull @Valid final UpdateAccessDTO request);

    /**
     * Transfer the ownership of an account; a person as previous owner keeps a {@code MANAGE}
     * entry, if an organization was the owner the current person gets it instead. 403
     * without the permission {@code MANAGE}.
     */
    @PUT
    @Path("{id}/access/owner")
    AccessDTO transferOwnership(@PathParam("id") final UUID id,
            @NotNull @Valid final TransferOwnershipDTO request);
}
