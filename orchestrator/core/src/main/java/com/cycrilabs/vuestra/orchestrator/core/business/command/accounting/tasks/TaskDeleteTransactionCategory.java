package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.categories.boundary.CategoriesService;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.DeleteCategoryDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;

import io.quarkus.logging.Log;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteTransactionCategory extends ServiceTask {
    private final CategoriesService categoriesService;

    @Override
    protected void execute() throws Exception {
        final DeleteCategoryDTO payload =
                getVariable(ProcessConstants.PAYLOAD, DeleteCategoryDTO.class);
        final var requestPayload =
                new com.cycrilabs.vuestra.accounting.api.categories.entity.DeleteCategoryDTO();
        requestPayload.setNewCategory(payload.getNewCategory());

        try {
            categoriesService.delete(payload.getCategory(), requestPayload);
        } catch (final Exception e) {
            Log.errorf("Failed to delete category: %s", e.getMessage());
            throw e;
        }
    }
}
