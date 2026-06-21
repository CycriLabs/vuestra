package com.cycrilabs.vuestra.nexus.core.accounting.control;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.nexus.api.accounting.boundary.AccountingService;
import com.cycrilabs.vuestra.nexus.api.accounting.entity.ChatRequestDTO;
import com.cycrilabs.vuestra.nexus.core.accounting.boundary.AccountingAi;

@RequiredArgsConstructor
@RequestScoped
public class AccountingServiceImpl implements AccountingService {
    private final AccountingAi service;

    @Override
    public String chat(final ChatRequestDTO request) {
        return service.chat(request.getUserMessage(), request.getSystemMessage());
    }
}
