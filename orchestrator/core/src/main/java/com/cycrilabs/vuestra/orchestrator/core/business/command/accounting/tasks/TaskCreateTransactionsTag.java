package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import org.cibseven.bpm.engine.delegate.BpmnError;

import com.cycrilabs.vuestra.accounting.api.tags.boundary.TagsService;
import com.cycrilabs.vuestra.accounting.api.tags.entity.CreateTagDTO;
import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.utility.json.JsonUtil;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateTransactionsTag extends ServiceTask {
    private final TagsService tagsService;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final CreateTagDTO payload =
                generalVariableAccessor.getPayload(CreateTagDTO.class);
        payload.setCreator(generalVariableAccessor.getCreator());

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new BpmnError("VALIDATION_ERROR", JsonUtil.toJson(validationResult));
            }
        }

        if (!validateOnly) {
            final TagDTO tag = tagsService.create(payload);
            generalVariableAccessor.setProcessResult(tag);
        }
    }
}
