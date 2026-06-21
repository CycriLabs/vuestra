package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.tags.boundary.TagsService;
import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.TagsQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class TagsQueryServiceImpl implements TagsQueryService {
    private final TagsService service;

    @Override
    public ListDTO<TagDTO> read(final PageRequestDTO listRequestParam) {
        return service.read(listRequestParam);
    }

    @Override
    public TagDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id);
    }
}
