package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface AccountsQueryService {
    ListDTO<AccountDTO> read(@Valid final PageRequestDTO listRequestParamDTO);

    AccountDTO read(final UUID id) throws DataNotFoundException;

    /**
     * Owner, visibility and entries of an account, with names; requires {@code MANAGE}.
     */
    AccessDTO readAccess(final UUID id) throws DataNotFoundException;
}
