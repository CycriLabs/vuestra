package com.cycrilabs.vuestra.nexus.web;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.nexus.client.rest.Resources;
import com.cycrilabs.vuestra.nexus.client.rest.accounting.boundary.AccountingResource;
import com.cycrilabs.vuestra.nexus.client.rest.chat.boundary.ChatResource;
import com.cycrilabs.vuestra.nexus.client.rest.receipts.boundary.ReceiptsResource;

@RequiredArgsConstructor
@RequestScoped
public class AiNexusResourceImpl implements Resources {
    private final AccountingResource accountingResource;
    private final ChatResource chatResource;
    private final ReceiptsResource receiptsResource;

    @Override
    public AccountingResource accounting() {
        return accountingResource;
    }

    @Override
    public ChatResource chat() {
        return chatResource;
    }

    @Override
    public ReceiptsResource receipts() {
        return receiptsResource;
    }
}
