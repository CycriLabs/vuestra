package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.categories.boundary.CategoriesService;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateDefaultTransactionCategories extends ServiceTask {
    private final CategoriesService categoriesService;

    @Override
    protected void execute() throws Exception {
        final ListDTO<CategoryDTO> result = categoriesService.createDefaults();
        generalVariableAccessor.setProcessResult(result);
    }
}
