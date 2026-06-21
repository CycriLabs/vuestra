package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.categories.boundary.CategoriesService;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;

import io.quarkus.logging.Log;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteAllTransactionCategories extends ServiceTask {
    private final CategoriesService categoriesService;

    @Override
    protected void execute() throws Exception {
        try {
            categoriesService.deleteAll();
        } catch (final Exception e) {
            Log.errorf("Failed to delete all categories: %s", e.getMessage());
            throw e;
        }
    }
}
