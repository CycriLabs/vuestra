package com.cycrilabs.vuestra.accounting.core.accounts.control;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.boundary.AccountsService;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.UpdateAccountDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.boundary.AccountsRepository;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.balances.boundary.BalancesRepository;
import com.cycrilabs.vuestra.accounting.core.balances.control.AccountBalanceSync;
import com.cycrilabs.vuestra.accounting.core.balances.entity.CurrentBalance;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AccessEvaluator;
import com.cycrilabs.vuestra.acl.ext.control.AccessGuard;
import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class AccountsServiceImpl implements AccountsService {
    private final AccountValidator validator;
    private final AccountsRepository repository;
    private final AccountMapper mapper;
    private final AccountBalanceSync balanceSync;
    private final BalancesRepository balancesRepository;

    @Override
    public AccountDTO create(final CreateAccountDTO payload) {
        validator.validate(payload);
        final Account entity = mapper.fromDTO(payload);
        applyAccess(entity, payload);
        repository.persist(entity);
        repository.persistOpeningBalance(entity, payload.getInitialBalance());
        balanceSync.recalculate(entity.getId(), null);
        return toDTO(entity, balancesRepository.findCurrent(entity.getId()),
                AccessContext.system());
    }

    @Override
    public ListDTO<AccountDTO> read(final PageRequestDTO listRequestParamDTO,
            final AccessContext context) {
        final List<Account> accounts =
                repository.find(listRequestParamDTO.getTop(), listRequestParamDTO.getSkip(),
                        context).toList();
        final Map<UUID, CurrentBalance> balances = balancesRepository.findCurrent(accounts.stream()
                .map(Account::getId)
                .toList());
        final List<AccountDTO> result = accounts.stream()
                .map(account -> toDTO(account,
                        balances.getOrDefault(account.getId(), CurrentBalance.ZERO), context))
                .toList();
        final Long count = repository.count(context);
        return new ListDTO<>(result, count);
    }

    @Override
    public AccountDTO read(final UUID id, final AccessContext context)
            throws DataNotFoundException {
        final Account entity = repository.findById(id);
        AccessGuard.require(entity, entity.getAclEntries(), context, Permission.READ, "Account",
                id);
        return toDTO(entity, balancesRepository.findCurrent(id), context);
    }

    @Override
    public void update(final UUID id, final UpdateAccountDTO payload) throws DataNotFoundException {
        final Account entity = repository.findById(id);
        validator.validate(payload, entity);
        mapper.patchDTO(payload, entity);
    }

    /**
     * Set owner, visibility and entries of a new account from the DTO, as the orchestrator
     * prepared them.
     */
    static void applyAccess(final Account entity, final CreateAccountDTO payload) {
        if (payload.getOwnerType() != null && payload.getOwnerId() != null) {
            entity.setOwnership(new Ownership(
                    new Principal(payload.getOwnerType(), payload.getOwnerId())));
        }
        entity.setVisibility(Objects.requireNonNullElse(payload.getVisibility(),
                Visibility.PRIVATE));
        payload.getEntries().stream()
                .map(GrantDTO::toGrant)
                .forEach(entity::addAclEntry);
    }

    private AccountDTO toDTO(final Account account, final CurrentBalance balance,
            final AccessContext context) {
        final AccountDTO dto = mapper.toDTO(account, balance);
        dto.setMyPermission(AccessEvaluator.effective(account, account.getAclEntries(), context)
                .orElse(null));
        return dto;
    }
}
