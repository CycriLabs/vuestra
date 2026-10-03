package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.projects.boundary.ProjectsService;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskAttachWorkflowToProject extends ServiceTask {
    private final ProjectsService projectsService;

    @Override
    protected void execute() throws Exception {
        final String projectSlug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        final WorkflowDTO workflow =
                getVariable(ProcessConstants.PROCESS_RESULT, WorkflowDTO.class);

        final UpdateProjectDTO update = new UpdateProjectDTO();
        update.setWorkflowId(workflow.getId());
        projectsService.update(projectSlug, update);
    }
}
