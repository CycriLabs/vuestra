package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.client.rest.shared.entity.DataFilterParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.entity.TransactionsFilterParamDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.entity.TransactionReceiptDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccountTransactionsQueryResource {
    @GET
    ListDTO<TransactionDTO> read(@PathParam("accountId") final UUID accountId,
            @BeanParam @Valid final TransactionsFilterParamDTO filterParams);

    @GET
    @Path("data")
    ListDTO<DataPointDTO> readData(@PathParam("accountId") final UUID accountId,
            @BeanParam @Valid final DataFilterParamDTO filterParams);

    /**
     * List the receipts of a transaction, newest first.
     */
    @GET
    @Path("{transactionId}/receipts")
    ListDTO<TransactionReceiptDTO> readReceipts(@PathParam("accountId") final UUID accountId,
            @PathParam("transactionId") final UUID transactionId);

    /**
     * Download a receipt of a transaction.
     */
    @GET
    @Path("{transactionId}/receipts/{attachmentId}/download")
    @Produces(MediaType.WILDCARD)
    Response downloadReceipt(@PathParam("accountId") final UUID accountId,
            @PathParam("transactionId") final UUID transactionId,
            @PathParam("attachmentId") final UUID attachmentId);
}
