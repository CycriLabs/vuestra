package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.categories.boundary.CategoriesService;
import com.cycrilabs.vuestra.accounting.api.categories.entity.UpdateCategoryDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.utility.json.JsonUtil;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

import io.quarkus.logging.Log;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateCategory extends ServiceTask {
    private final CategoriesService categoriesService;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID categoryId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UpdateCategoryDTO payload =
                generalVariableAccessor.getPayload(UpdateCategoryDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                Log.infof("Validation failed: %s", JsonUtil.toJson(validationResult));
                throw new ProcessValidationError(validationResult);
            }

            AccountingTaskErrors.requireExisting("Category", categoryId,
                    () -> categoriesService.read(categoryId));
        }

        if (!validateOnly) {
            AccountingTaskErrors.reportExpected("Could not update category",
                    () -> categoriesService.update(categoryId, payload));
        }
    }
}
