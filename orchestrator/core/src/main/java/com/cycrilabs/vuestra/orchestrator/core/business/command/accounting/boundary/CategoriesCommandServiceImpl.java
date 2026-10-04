package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CreateCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.MoveCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.UpdateCategoryDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.CategoriesCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.DeleteCategoryDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateCategoryProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateDefaultCategoriesProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.DeleteCategoryProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.MoveCategoryProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateCategoryProcess;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class CategoriesCommandServiceImpl implements CategoriesCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<ListDTO<CategoryDTO>> createDefaults(
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return processStarter.startProcess(CreateDefaultCategoriesProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<CategoryDTO> create(
            final ProcessRequestDTO<CreateCategoryDTO> request) {
        return processStarter.startProcess(CreateCategoryProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID id,
            final ProcessRequestDTO<UpdateCategoryDTO> request) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(UpdateCategoryProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<Void> move(final UUID id,
            final ProcessRequestDTO<MoveCategoryDTO> request) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(MoveCategoryProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final ProcessRequestDTO<DeleteCategoryDTO> request) {
        return processStarter.startProcess(DeleteCategoryProcess.class, request);
    }
}
