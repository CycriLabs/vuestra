package com.cycrilabs.vuestra.accounting.api.tags.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.AddTagDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Tags of ledger entries: transactions, trades and valuations.
 */
public interface EntryTagsService {
    ListDTO<TagDTO> read(UUID entryId) throws DataNotFoundException;

    /**
     * Adds the tag to the entry; adding a tag twice has no effect.
     */
    void add(UUID entryId, AddTagDTO payload) throws DataNotFoundException;

    void remove(UUID entryId, UUID tagId) throws DataNotFoundException;
}
