package com.cycrilabs.vuestra.nexus.api.accounting.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.nexus.api.accounting.entity.ChatRequestDTO;

public interface AccountingService {
    String chat(final @Valid @NotNull ChatRequestDTO request);
}
