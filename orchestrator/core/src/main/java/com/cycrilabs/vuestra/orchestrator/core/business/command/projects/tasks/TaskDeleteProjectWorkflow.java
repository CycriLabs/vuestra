package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import org.hibernate.jdbc.Work;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.shared.entity.SharedProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.workflows.boundary.WorkflowsService;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteProjectWorkflow extends ServiceTask {
    private final WorkflowsService workflowService;

    @Override
    protected void execute() throws Exception {
        final UUID id = getVariable(SharedProcessConstants.SYSTEM_IDENTIFIER, UUID.class);
        try  {
            workflowService.delete(id);
            // TODO adapt results
            setVariable(ProcessConstants.PROCESS_RESULT, Integer.valueOf(200));
        } catch (final Exception e) {
            setVariable(ProcessConstants.PROCESS_RESULT, Integer.valueOf(Response.Status.BAD_REQUEST.getStatusCode()));
        }
    }
}
