package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.projects.boundary.ProjectsService;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateProject extends ServiceTask {
    private final ProjectsService projectsService;

    @Override
    public void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final String projectSlug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        final UpdateProjectDTO payload = generalVariableAccessor.getPayload(UpdateProjectDTO.class);

        if (!validateOnly) {
            try {
                projectsService.update(projectSlug, payload);
                // TODO adapt results
                setVariable(ProcessConstants.PROCESS_RESULT, Integer.valueOf(200));
            } catch (final Exception e) {
                setVariable(ProcessConstants.PROCESS_RESULT,
                        Integer.valueOf(Response.Status.BAD_REQUEST.getStatusCode()));
            }
        }
    }
}
