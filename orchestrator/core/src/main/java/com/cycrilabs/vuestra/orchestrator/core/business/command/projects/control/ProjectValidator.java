package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.projects.api.projects.boundary.ProjectsService;

@RequiredArgsConstructor
@RequestScoped
public class ProjectValidator {
    private final ProjectsService projectsService;

    public boolean validateProjectExists(final String projectSlug) {
        try {
            projectsService.read(projectSlug, AccessContext.system());
            return true;
        } catch (final Exception e) {
            return false;
        }
    }
}
