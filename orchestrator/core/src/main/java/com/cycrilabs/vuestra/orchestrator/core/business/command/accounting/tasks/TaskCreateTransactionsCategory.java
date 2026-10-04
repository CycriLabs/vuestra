package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.categories.boundary.CategoriesService;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CreateCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.InvalidCategoryException;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateTransactionsCategory extends ServiceTask {
    private final CategoriesService categoriesService;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final CreateCategoryDTO payload =
                generalVariableAccessor.getPayload(CreateCategoryDTO.class);
        payload.setCreator(generalVariableAccessor.getCreator());

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
        }

        if (!validateOnly) {
            try {
                final CategoryDTO result = categoriesService.create(payload);
                generalVariableAccessor.setProcessResult(result);
            } catch (final InvalidCategoryException e) {
                throw new ProcessValidationError(e.getMessage());
            }
        }
    }
}
