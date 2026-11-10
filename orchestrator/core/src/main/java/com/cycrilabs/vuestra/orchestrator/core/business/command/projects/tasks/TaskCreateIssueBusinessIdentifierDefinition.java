package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.business.identifiers.api.definitions.boundary.BusinessIdentifierDefinitionsService;
import com.cycrilabs.vuestra.business.identifiers.api.definitions.boundary.InvalidIdentifierPatternException;
import com.cycrilabs.vuestra.business.identifiers.api.definitions.entity.BusinessIdentifierDefinitionDTO;
import com.cycrilabs.vuestra.business.identifiers.api.definitions.entity.CreateBusinessIdentifierDefinitionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.CreateProjectPayloadDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateIssueBusinessIdentifierDefinition extends ServiceTask {
    private final BusinessIdentifierDefinitionsService businessIdentifierDefinitionsService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    public void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();

        final CreateProjectPayloadDTO processPayload =
                generalVariableAccessor.getPayload(CreateProjectPayloadDTO.class);
        final CreateBusinessIdentifierDefinitionDTO payload =
                processPayload.getIdentifierDefinition();
        payload.setStart(1);

        try {
            requestExecutionContext.setValidateOnly(validateOnly);
            final BusinessIdentifierDefinitionDTO result =
                    businessIdentifierDefinitionsService.create(payload);

            if (!validateOnly) {
                setVariable(ProjectProcessConstants.ISSUE_PATTERN_IDENTIFIER,
                        result.getPatternId());
            }
        } catch (final InvalidIdentifierPatternException | DuplicateEntityKeyException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
