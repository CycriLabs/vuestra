package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.UpdateAccountDTO;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface AccountsCommandService {
    ProcessResponseDTO<AccountDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateAccountDTO> payload);

    ProcessResponseDTO<Void> update(final UUID id,
            final @NotNull @Valid ProcessRequestDTO<UpdateAccountDTO> payload);

    /**
     * Replace visibility and entries of an account; requires {@code MANAGE}.
     *
     * @return the saved access, with names
     */
    AccessDTO updateAccess(final UUID id, @NotNull @Valid final UpdateAccessDTO request)
            throws DataNotFoundException;

    /**
     * Transfer the ownership of an account to the current person, one of the person's active
     * organizations or another person; requires {@code MANAGE}, which a person as
     * previous owner keeps; if an organization was the owner, the current person keeps it instead.
     *
     * @return the saved access, with names
     */
    AccessDTO transferOwnership(final UUID id,
            @NotNull @Valid final TransferOwnershipDTO request) throws DataNotFoundException;
}
