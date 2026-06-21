package com.cycrilabs.vuestra.nexus.ai.api;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.nexus.ai.api.accounting.boundary.AccountingResource;
import com.cycrilabs.vuestra.nexus.ai.api.chat.boundary.ChatResource;
import com.cycrilabs.vuestra.nexus.ai.api.receipts.boundary.ReceiptsResource;

@Path("/")
public interface Resources {
    @Path("accounting")
    AccountingResource accounting();

    @Path("chat")
    ChatResource chat();

    @Path("receipts")
    ReceiptsResource receipts();
}
