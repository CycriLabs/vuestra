package com.cycrilabs.vuestra.projects.api.projects.boundary;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.projects.api.projects.entity.CreateProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectsRequestDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

/**
 * Projects. Creating, changing and deleting projects runs in process tasks; the orchestrator
 * checks the access with {@link
 * com.cycrilabs.vuestra.projects.api.access.boundary.ProjectAccessService} before it starts the
 * process.
 */
public interface ProjectsService {
    /**
     * Create a project with the owner, visibility and entries of the DTO.
     */
    ProjectDTO create(@NotNull CreateProjectDTO project) throws DataNotFoundException,
            DuplicateEntityKeyException;

    /**
     * Read the projects the context may read.
     */
    ListDTO<ProjectDTO> read(@NotNull ProjectsRequestDTO requestParams,
            @NotNull AccessContext context);

    /**
     * Read a project the context may read, with the context's permission on it.
     */
    ProjectDTO read(@NotNull String slug, @NotNull AccessContext context)
            throws DataNotFoundException;

    void update(@NotNull String slug, @NotNull UpdateProjectDTO project)
            throws DataNotFoundException;

    void delete(@NotNull String slug) throws DataNotFoundException;

    ListDTO<String> getProjectAssignees(String slug, PageRequestDTO requestParams) throws
            DataNotFoundException;
}
