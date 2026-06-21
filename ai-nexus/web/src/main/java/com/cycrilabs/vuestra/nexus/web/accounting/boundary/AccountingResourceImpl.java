package com.cycrilabs.vuestra.nexus.web.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.nexus.api.accounting.boundary.AccountingService;
import com.cycrilabs.vuestra.nexus.api.accounting.entity.ChatRequestDTO;
import com.cycrilabs.vuestra.nexus.client.rest.accounting.boundary.AccountingResource;

@RequiredArgsConstructor
@RequestScoped
public class AccountingResourceImpl implements AccountingResource {
    private final AccountingService service;

    @Override
    public String chat(final ChatRequestDTO request) {
        return service.chat(request);
    }
}
