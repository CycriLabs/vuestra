package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.issues.boundary.IssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskBulkDeleteIssues extends ServiceTask {
    private final IssuesService issuesService;

    @Override
    protected void execute() {
        final BulkDeleteIssuesDTO payload =
                generalVariableAccessor.getPayload(BulkDeleteIssuesDTO.class);

        if (generalVariableAccessor.isValidateOnly()) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            return;
        }

        generalVariableAccessor.setProcessResult(issuesService.bulkDelete(payload));
    }
}
