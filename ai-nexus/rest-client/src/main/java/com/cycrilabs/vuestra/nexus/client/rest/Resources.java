package com.cycrilabs.vuestra.nexus.client.rest;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.nexus.client.rest.accounting.boundary.AccountingResource;
import com.cycrilabs.vuestra.nexus.client.rest.chat.boundary.ChatResource;
import com.cycrilabs.vuestra.nexus.client.rest.receipts.boundary.ReceiptsResource;

@Path("/")
public interface Resources {
    @Path("accounting")
    AccountingResource accounting();

    @Path("chat")
    ChatResource chat();

    @Path("receipts")
    ReceiptsResource receipts();
}
