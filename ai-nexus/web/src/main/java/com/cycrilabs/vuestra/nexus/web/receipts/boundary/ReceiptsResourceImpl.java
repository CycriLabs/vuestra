package com.cycrilabs.vuestra.nexus.web.receipts.boundary;

import java.io.IOException;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.nexus.api.receipts.boundary.ReceiptsService;
import com.cycrilabs.vuestra.nexus.api.receipts.entity.ReceiptDTO;
import com.cycrilabs.vuestra.nexus.client.rest.receipts.boundary.ReceiptsResource;
import com.cycrilabs.vuestra.nexus.client.rest.receipts.entity.ParseReceiptMultipartFormDTO;

@RequiredArgsConstructor
@RequestScoped
public class ReceiptsResourceImpl implements ReceiptsResource {
    private final ReceiptsService service;

    @RolesAllowed("ai-nexus.receipts.parse")
    @Override
    public ReceiptDTO parse(final ParseReceiptMultipartFormDTO input) {
        if (input.getReceipt() == null) {
            throw new BadRequestException("No image provided");
        }

        try {
            return service.parse(input.getReceipt());
        } catch (final IllegalArgumentException | IOException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
