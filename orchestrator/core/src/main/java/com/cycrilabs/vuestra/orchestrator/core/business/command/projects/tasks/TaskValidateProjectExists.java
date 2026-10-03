package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import java.text.MessageFormat;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.ProjectValidator;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskValidateProjectExists extends ServiceTask {
    private final ProjectValidator projectValidator;

    @Override
    protected void execute() throws Exception {
        final String projectSlug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        if (projectSlug == null) {
            // no project to attach to, nothing to validate
            return;
        }
        final boolean projectExists = projectValidator.validateProjectExists(projectSlug);
        if (!projectExists) {
            throw new ProcessValidationError(
                    MessageFormat.format("Project \"{0}\" is not existing.", projectSlug));
        }
    }
}
