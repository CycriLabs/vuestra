package com.cycrilabs.vuestra.accounting.api.accounts.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.DataFilterDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface AccountBalancesService {
    ListDTO<DataPointDTO> read(final UUID accountId, final DataFilterDTO filterParams) throws
            DataNotFoundException;
}
