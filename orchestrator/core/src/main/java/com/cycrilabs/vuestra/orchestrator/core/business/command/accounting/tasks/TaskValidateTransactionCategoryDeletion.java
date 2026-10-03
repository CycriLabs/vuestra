package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.text.MessageFormat;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.categories.boundary.CategoriesService;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.DeleteCategoryDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;

import io.quarkus.logging.Log;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskValidateTransactionCategoryDeletion extends ServiceTask {
    private final CategoriesService categoriesService;

    @Override
    protected void execute() throws Exception {
        final DeleteCategoryDTO payload =
                getVariable(ProcessConstants.PAYLOAD, DeleteCategoryDTO.class);
        if (payload.getCategory() != null && payload.getNewCategory() != null
                && payload.getCategory().equals(payload.getNewCategory())) {
            Log.errorf("Category and new category IDs are the same: %s",
                    payload.getCategory());
            throw new ProcessValidationError("Category and new category IDs cannot be the same.");
        }

        try {
            if (payload.getCategory() != null) {
                final CategoryDTO category = categoriesService.read(payload.getCategory());
                assert category != null : "Category not found but no exception thrown by service";
            }

            if (payload.getCategory() != null && payload.getNewCategory() != null) {
                final CategoryDTO newCategory = categoriesService.read(payload.getNewCategory());
                assert newCategory
                        != null : "New category not found but no exception thrown by service";
            }
        } catch (final Exception e) {
            Log.errorf("Validation failed: %s", e.getMessage());
            throw new ProcessValidationError(
                    MessageFormat.format("Category with ID \"{0}\" not found.",
                            payload.getCategory()));
        }
    }
}
