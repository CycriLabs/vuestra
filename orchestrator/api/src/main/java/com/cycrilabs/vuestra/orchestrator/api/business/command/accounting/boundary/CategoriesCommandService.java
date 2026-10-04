package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.PathParam;

import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CreateCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.MoveCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.UpdateCategoryDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.DeleteCategoryDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

public interface CategoriesCommandService {
    ProcessResponseDTO<ListDTO<CategoryDTO>> createDefaults(
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> request);

    ProcessResponseDTO<CategoryDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateCategoryDTO> payload);

    ProcessResponseDTO<Void> update(@PathParam("id") final UUID id,
            final @NotNull @Valid ProcessRequestDTO<UpdateCategoryDTO> payload);

    ProcessResponseDTO<Void> move(@PathParam("id") final UUID id,
            final @NotNull @Valid ProcessRequestDTO<MoveCategoryDTO> payload);

    ProcessResponseDTO<Void> delete(
            @NotNull @Valid final ProcessRequestDTO<DeleteCategoryDTO> payload);
}
