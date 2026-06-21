package com.cycrilabs.vuestra.accounting.api.transactions.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.AddTagDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface TransactionTagsService {
    ListDTO<TagDTO> readAll(UUID transactionId) throws DataNotFoundException;

    void add(UUID transactionId, AddTagDTO payload) throws DataNotFoundException;
}
