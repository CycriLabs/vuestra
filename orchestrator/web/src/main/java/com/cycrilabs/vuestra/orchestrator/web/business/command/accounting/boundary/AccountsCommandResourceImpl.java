package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.UpdateAccountDTO;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.AccountsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.AccountsCommandResource;
import com.cycrilabs.vuestra.orchestrator.web.business.command.access.boundary.AccessErrors;

@RequiredArgsConstructor
@RequestScoped
public class AccountsCommandResourceImpl implements AccountsCommandResource {
    private final AccountsCommandService service;

    @Override
    public ProcessResponseDTO<AccountDTO> create(
            final ProcessRequestDTO<CreateAccountDTO> request) {
        return service.create(request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID id,
            final ProcessRequestDTO<UpdateAccountDTO> request) {
        return service.update(id, request);
    }

    @Override
    public AccessDTO updateAccess(final UUID id, final UpdateAccessDTO request) {
        return AccessErrors.answer(() -> service.updateAccess(id, request));
    }

    @Override
    public AccessDTO transferOwnership(final UUID id, final TransferOwnershipDTO request) {
        return AccessErrors.answer(() -> service.transferOwnership(id, request));
    }
}
