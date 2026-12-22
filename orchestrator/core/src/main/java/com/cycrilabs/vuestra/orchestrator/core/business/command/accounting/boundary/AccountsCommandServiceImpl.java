package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.access.boundary.AccountAccessService;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.UpdateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.permissions.AccountingPermissions;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.AccountsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.AccountAccessDefaults;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateAccountProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateAccountProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.access.Principals;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountsCommandServiceImpl implements AccountsCommandService {
    private final AccountAccess accountAccess;
    private final AccountAccessService accountAccessService;
    private final Principals principals;
    private final ProcessStarter processStarter;

    @RolesAllowed(AccountingPermissions.ACCOUNTS_CREATE)
    @Override
    public ProcessResponseDTO<AccountDTO> create(
            final ProcessRequestDTO<CreateAccountDTO> request) {
        if (request.getData() != null) {
            AccountAccessDefaults.apply(request.getData(), accountAccess.context());
        }
        return processStarter.startProcess(CreateAccountProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID id,
            final ProcessRequestDTO<UpdateAccountDTO> request) {
        accountAccess.requireAccount(id, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(UpdateAccountProcess.class, request, variables);
    }

    @Override
    public AccessDTO updateAccess(final UUID id, final UpdateAccessDTO request)
            throws DataNotFoundException {
        final AccessContext context = accountAccess.context();
        principals.requireAddedPersons(accountAccessService.readAccess(id, context),
                request.getEntries());
        return principals.resolve(accountAccessService.updateAccess(id, request, context));
    }

    @Override
    public AccessDTO transferOwnership(final UUID id, final TransferOwnershipDTO request)
            throws DataNotFoundException {
        accountAccess.requireAccount(id, Permission.MANAGE);
        if (request.getOwnerType() == PrincipalType.PERSON) {
            principals.requirePersons(Set.of(request.getOwnerId()));
        }
        return principals.resolve(accountAccessService.transferOwnership(id, request,
                accountAccess.context()));
    }
}
