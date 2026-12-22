package com.cycrilabs.vuestra.accounting.core.access.control;

import java.text.MessageFormat;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.access.boundary.AccountAccessService;
import com.cycrilabs.vuestra.accounting.core.accounts.boundary.AccountsRepository;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.entries.boundary.EntriesRepository;
import com.cycrilabs.vuestra.accounting.core.entries.entity.Entry;
import com.cycrilabs.vuestra.accounting.core.transfers.boundary.TransfersRepository;
import com.cycrilabs.vuestra.accounting.core.transfers.entity.Transfer;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AccessEvaluator;
import com.cycrilabs.vuestra.acl.ext.control.AccessGuard;
import com.cycrilabs.vuestra.acl.ext.control.AclEntries;
import com.cycrilabs.vuestra.acl.ext.control.OwnershipTransfer;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional(dontRollbackOn = { DataNotFoundException.class, AccessDeniedException.class })
@RequestScoped
public class AccountAccessServiceImpl implements AccountAccessService {
    private final AccountsRepository accountsRepository;
    private final EntriesRepository entriesRepository;
    private final TransfersRepository transfersRepository;

    @Override
    public Permission requireAccount(final UUID accountId, final AccessContext context,
            final Permission required) throws DataNotFoundException {
        return AccessGuard.require(effective(accountsRepository.findById(accountId), context),
                required, "Account", accountId);
    }

    @Override
    public Permission requireEntry(final UUID entryId, final AccessContext context,
            final Permission required) throws DataNotFoundException {
        return require(entriesRepository.findById(entryId), context, required);
    }

    @Override
    public Permission requireEntry(final UUID accountId, final UUID entryId,
            final AccessContext context, final Permission required)
            throws DataNotFoundException {
        final Entry entry = entriesRepository.findById(entryId);
        if (!entry.getAccount().getId().equals(accountId)) {
            throw new DataNotFoundException(
                    MessageFormat.format("Entry \"{0}\" not found.", entryId));
        }
        return require(entry, context, required);
    }

    @Override
    public Permission requireTransfer(final UUID transferId, final AccessContext context,
            final Permission required) throws DataNotFoundException {
        final Transfer transfer = transfersRepository.findById(transferId);
        return AccessGuard.require(ofTransfer(
                        effective(transfer.getOutflowTransaction().getAccount(), context),
                        effective(transfer.getInflowTransaction().getAccount(), context)),
                required, "Transfer", transferId);
    }

    @Override
    public AccessDTO readAccess(final UUID accountId, final AccessContext context)
            throws DataNotFoundException {
        return toDTO(requireManaged(accountId, context), context);
    }

    @Override
    public AccessDTO updateAccess(final UUID accountId, final UpdateAccessDTO access,
            final AccessContext context) throws DataNotFoundException {
        final Account account = requireManaged(accountId, context);
        AclEntries.replace(account.getAclEntries(),
                access.getEntries().stream().map(GrantDTO::toGrant).toList(), context,
                account::addAclEntry);
        account.setVisibility(access.getVisibility());
        return toDTO(account, context);
    }

    @Override
    public AccessDTO transferOwnership(final UUID accountId, final TransferOwnershipDTO transfer,
            final AccessContext context) throws DataNotFoundException {
        final Account account = requireManaged(accountId, context);
        final Principal target = transfer.toPrincipal();
        final Ownership ownership = account.getOwnership();
        final Principal owner = ownership == null ? null : ownership.owner();
        OwnershipTransfer.transfer(owner, Permission.MANAGE, target, context)
                .ifPresent(grant -> AclEntries.put(account.getAclEntries(), grant,
                        account::addAclEntry));
        if (!target.equals(owner)) {
            account.setOwnership(new Ownership(target));
        }
        return toDTO(account, context);
    }

    private Account requireManaged(final UUID accountId, final AccessContext context)
            throws DataNotFoundException {
        final Account account = accountsRepository.findById(accountId);
        AccessGuard.require(effective(account, context), Permission.MANAGE, "Account", accountId);
        return account;
    }

    private static AccessDTO toDTO(final Account account, final AccessContext context) {
        return AccessDTO.of(account, account.getAclEntries(),
                effective(account, context).orElse(null));
    }

    private static Permission require(final Entry entry, final AccessContext context,
            final Permission required) throws DataNotFoundException {
        return AccessGuard.require(effective(entry.getAccount(), context), required, "Entry",
                entry.getId());
    }

    private static Optional<Permission> effective(final Account account,
            final AccessContext context) {
        return AccessEvaluator.effective(account, account.getAclEntries(), context);
    }

    /**
     * The effective permission on a transfer between accounts with the given ones: the lower one
     * if both accounts are readable, {@link Permission#READ} if only one is.
     */
    static Optional<Permission> ofTransfer(final Optional<Permission> outflow,
            final Optional<Permission> inflow) {
        if (outflow.isPresent() && inflow.isPresent()) {
            return outflow.get().includes(inflow.get()) ? inflow : outflow;
        }
        return outflow.or(() -> inflow).map(permission -> Permission.READ);
    }
}
