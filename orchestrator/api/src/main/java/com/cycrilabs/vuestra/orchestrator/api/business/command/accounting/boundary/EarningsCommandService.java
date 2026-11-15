package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;

public interface EarningsCommandService {
    EarningsSyncDTO synchronize(
            @NotNull @Valid final SyncEarningsDTO payload);
}
