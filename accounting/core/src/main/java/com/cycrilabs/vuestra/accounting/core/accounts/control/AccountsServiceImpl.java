package com.cycrilabs.vuestra.accounting.core.accounts.control;

import java.util.List;
import java.util.Map;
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
        repository.persist(entity);
        repository.persistOpeningBalance(entity, payload.getInitialBalance());
        balanceSync.recalculate(entity.getId(), null);
        return mapper.toDTO(entity, balancesRepository.findCurrent(entity.getId()));
    }

    @Override
    public ListDTO<AccountDTO> read(final PageRequestDTO listRequestParamDTO) {
        final List<Account> accounts =
                repository.findAll(listRequestParamDTO.getTop(), listRequestParamDTO.getSkip())
                        .toList();
        final Map<UUID, CurrentBalance> balances = balancesRepository.findCurrent(accounts.stream()
                .map(Account::getId)
                .toList());
        final List<AccountDTO> result = accounts.stream()
                .map(account -> mapper.toDTO(account,
                        balances.getOrDefault(account.getId(), CurrentBalance.ZERO)))
                .toList();
        final Long count = repository.count();
        return new ListDTO<>(result, count);
    }

    @Override
    public AccountDTO read(final UUID id) throws DataNotFoundException {
        final Account entity = repository.findById(id);
        return mapper.toDTO(entity, balancesRepository.findCurrent(id));
    }

    @Override
    public void update(final UUID id, final UpdateAccountDTO payload) throws DataNotFoundException {
        final Account entity = repository.findById(id);
        validator.validate(payload, entity);
        mapper.patchDTO(payload, entity);
    }
}
