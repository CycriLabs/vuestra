package com.cycrilabs.vuestra.nexus.client.rest.receipts.boundary;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.nexus.api.receipts.entity.ReceiptDTO;
import com.cycrilabs.vuestra.nexus.client.rest.receipts.entity.ParseReceiptMultipartFormDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ReceiptsResource {
    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    ReceiptDTO parse(final ParseReceiptMultipartFormDTO input);
}
