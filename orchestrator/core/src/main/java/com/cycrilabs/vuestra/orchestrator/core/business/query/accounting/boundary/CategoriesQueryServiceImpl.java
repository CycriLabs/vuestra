package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.categories.boundary.CategoriesService;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.CategoriesQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class CategoriesQueryServiceImpl implements CategoriesQueryService {
    private final CategoriesService service;

    @Override
    public ListDTO<CategoryDTO> read(final PageRequestDTO listRequestParam) {
        return service.read(listRequestParam);
    }

    @Override
    public CategoryDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id);
    }
}
