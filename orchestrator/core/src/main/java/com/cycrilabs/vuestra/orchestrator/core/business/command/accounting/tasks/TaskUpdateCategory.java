package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.categories.boundary.CategoriesService;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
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

            final CategoryDTO result = categoriesService.read(categoryId);
            if (result == null) {
                throw new ProcessValidationError(
                        MessageFormat.format("Category with ID \"{0}\" not found.", categoryId));
            }
        }

        if (!validateOnly) {
            try {
                categoriesService.update(categoryId, payload);
            } catch (final Exception e) {
                throw new ProcessValidationError(
                        MessageFormat.format("Could not update category: {0}", e.getMessage()));
            }
        }
    }
}
