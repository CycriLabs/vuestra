package com.cycrilabs.vuestra.accounting.api.accounts.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.UpdateAccountDTO;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface AccountsService {
    AccountDTO create(final CreateAccountDTO payload);

    /**
     * The accounts the context may read.
     */
    ListDTO<AccountDTO> read(final PageRequestDTO pageRequest, final AccessContext context);

    /**
     * The account with the effective permission of the context.
     *
     * @throws DataNotFoundException if it does not exist or the context may not read it
     */
    AccountDTO read(final UUID id, final AccessContext context) throws DataNotFoundException;

    void update(final UUID id, final UpdateAccountDTO payload) throws DataNotFoundException;
}
