package com.cycrilabs.vuestra.projects.api.projects.boundary;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.projects.api.projects.entity.CreateProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectsRequestDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

public interface ProjectsService {
    ProjectDTO create(@NotNull CreateProjectDTO project) throws DataNotFoundException,
            DuplicateEntityKeyException;

    ListDTO<ProjectDTO> read(@NotNull ProjectsRequestDTO requestParams);

    ProjectDTO read(@NotNull String slug) throws DataNotFoundException;

    void update(@NotNull String slug, @NotNull UpdateProjectDTO project)
            throws DataNotFoundException;

    void delete(@NotNull String slug) throws DataNotFoundException;

    ListDTO<String> getProjectAssignees(String slug, PageRequestDTO requestParams) throws
            DataNotFoundException;
}
