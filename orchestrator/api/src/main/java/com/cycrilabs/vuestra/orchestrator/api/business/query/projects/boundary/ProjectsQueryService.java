package com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ProjectsQueryService {
    ListDTO<ProjectDTO> read(@Valid final ProjectsRequestDTO requestParams);

    ProjectDTO read(final String slug) throws DataNotFoundException;

    ListDTO<PersonDTO> getProjectAssignees(final String slug,
            @Valid final PageRequestDTO requestParams) throws DataNotFoundException;
}
