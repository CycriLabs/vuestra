package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.tags.boundary.TagsService;
import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.accounting.api.tags.entity.UpdateTagDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.utility.json.JsonUtil;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

import io.quarkus.logging.Log;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateTag extends ServiceTask {
    private final TagsService tagsService;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID tagId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UpdateTagDTO payload = generalVariableAccessor.getPayload(UpdateTagDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                Log.infof("Validation failed: %s", JsonUtil.toJson(validationResult));
                throw new ProcessValidationError(validationResult);
            }

            final TagDTO result = tagsService.read(tagId);
            if (result == null) {
                throw new ProcessValidationError(
                        MessageFormat.format("Tag with ID \"{0}\" not found.", tagId));
            }
        }

        if (!validateOnly) {
            try {
                tagsService.update(tagId, payload);
            } catch (final Exception e) {
                throw new ProcessValidationError(
                        MessageFormat.format("Could not update tag: {0}", e.getMessage()));
            }
        }
    }
}
