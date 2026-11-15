package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.SyncDividendsDTO;

public interface DividendsCommandService {
    DividendSyncDTO synchronize(
            @NotNull @Valid final SyncDividendsDTO payload);
}
