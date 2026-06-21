package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.issues.boundary.IssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskBulkDeleteIssues extends ServiceTask {
    private final IssuesService issuesService;

    @Override
    protected void execute() throws Exception {
        final BulkDeleteIssuesDTO payload =
                generalVariableAccessor.getPayload(BulkDeleteIssuesDTO.class);
        try {
            issuesService.bulkDelete(payload);
            // TODO Adapt results
            setVariable(ProcessConstants.PROCESS_RESULT, 200);
        } catch (final Exception e) {
            setVariable(ProcessConstants.PROCESS_RESULT, 400);
        }
    }
}
