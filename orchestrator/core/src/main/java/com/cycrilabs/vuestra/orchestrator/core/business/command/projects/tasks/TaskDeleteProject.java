package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.projects.boundary.ProjectsService;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteProject extends ServiceTask {
    private final ProjectsService projectsService;

    @Override
    protected void execute() throws Exception {
        final String slug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        try  {
            projectsService.delete(slug);
            // TODO adapt results
            setVariable(ProcessConstants.PROCESS_RESULT, Integer.valueOf(200));
        } catch (final Exception e) {
            setVariable(ProcessConstants.PROCESS_RESULT, Integer.valueOf(Response.Status.BAD_REQUEST.getStatusCode()));
        }
    }
}
