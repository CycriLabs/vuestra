package com.cycrilabs.vuestra.accounting.web.transactions.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionTagsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.AddTagDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.boundary.TransactionTagsResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class TransactionTagsResourceImpl implements TransactionTagsResource {
    private final TransactionTagsService controller;

    @Override
    public ListDTO<TagDTO> readAll(final UUID transactionId) {
        try {
            return controller.readAll(transactionId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public void addTag(final UUID transactionId, final AddTagDTO payload) {
        try {
            controller.add(transactionId, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
