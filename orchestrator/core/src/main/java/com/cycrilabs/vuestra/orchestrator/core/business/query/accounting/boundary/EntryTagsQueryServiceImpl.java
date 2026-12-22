package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.tags.boundary.EntryTagsService;
import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.EntryTagsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class EntryTagsQueryServiceImpl implements EntryTagsQueryService {
    private final AccountAccess accountAccess;
    private final EntryTagsService service;

    @Override
    public ListDTO<TagDTO> read(final UUID entryId) throws DataNotFoundException {
        accountAccess.requireEntry(entryId, Permission.READ);
        return service.read(entryId);
    }
}
