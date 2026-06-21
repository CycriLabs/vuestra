package com.cycrilabs.vuestra.nexus.core.accounting.boundary;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestMetadataDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.AccountsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.AccountsQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

import dev.langchain4j.agent.tool.Tool;

@RequiredArgsConstructor
@ApplicationScoped
public class AccountingTools {
    private final AccountsQueryService accountsQueryService;
    private final AccountsCommandService accountsCommandService;

    @Tool(
            name = "list_accounts",
            value = "Get the list of accounts"
    )
    public ListDTO<AccountDTO> accounts() {
        return accountsQueryService.read(PageRequestDTO.builder()
                .build());
    }

    @Tool(
            name = "create_new_account",
            value = "Create a new account"
    )
    public AccountDTO createAccount(final CreateAccountDTO payload) {
        final ProcessRequestDTO<CreateAccountDTO> request = new ProcessRequestDTO<>();
        request.setData(payload);
        request.setMetadata(new ProcessRequestMetadataDTO());
        // TODO: how do we set the correct owner of the account? Currently, this will be the service
        return accountsCommandService.create(request).getData();
    }
}
