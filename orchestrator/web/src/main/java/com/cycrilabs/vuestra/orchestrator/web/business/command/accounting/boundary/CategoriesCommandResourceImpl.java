package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CreateCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.MoveCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.UpdateCategoryDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.CategoriesCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.DeleteCategoryDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.CategoriesCommandResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class CategoriesCommandResourceImpl implements CategoriesCommandResource {
    private final CategoriesCommandService service;

    @Override
    public ProcessResponseDTO<ListDTO<CategoryDTO>> createDefaults(
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return service.createDefaults(request);
    }

    @Override
    public ProcessResponseDTO<CategoryDTO> create(
            final ProcessRequestDTO<CreateCategoryDTO> request) {
        return service.create(request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID id,
            final ProcessRequestDTO<UpdateCategoryDTO> request) {
        return service.update(id, request);
    }

    @Override
    public ProcessResponseDTO<Void> move(final UUID id,
            final ProcessRequestDTO<MoveCategoryDTO> request) {
        return service.move(id, request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final ProcessRequestDTO<DeleteCategoryDTO> request) {
        return service.delete(request);
    }
}
