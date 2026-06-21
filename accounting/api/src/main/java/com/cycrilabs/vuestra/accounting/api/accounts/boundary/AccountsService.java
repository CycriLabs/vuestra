package com.cycrilabs.vuestra.accounting.api.accounts.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.UpdateAccountDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface AccountsService {
    AccountDTO create(final CreateAccountDTO payload);

    ListDTO<AccountDTO> read(final PageRequestDTO pageRequest);

    AccountDTO read(final UUID id) throws DataNotFoundException;

    void update(final UUID id, final UpdateAccountDTO payload) throws DataNotFoundException;
}
