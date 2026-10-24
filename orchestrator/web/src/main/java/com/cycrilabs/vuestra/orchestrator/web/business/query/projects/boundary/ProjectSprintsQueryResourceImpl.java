package com.cycrilabs.vuestra.orchestrator.web.business.query.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectSprintsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.ProjectSprintsQueryResource;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.client.rest.sprints.entity.SprintsRequestParamDTO;
import com.cycrilabs.vuestra.projects.client.rest.sprints.entity.SprintsRequestParamMapper;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectSprintsQueryResourceImpl implements ProjectSprintsQueryResource {
    private final ProjectSprintsQueryService service;

    @Override
    public ListDTO<SprintDTO> read(final String projectSlug,
            final SprintsRequestParamDTO requestParams) {
        try {
            return service.read(projectSlug,
                    SprintsRequestParamMapper.toSprintsRequest(requestParams));
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public SprintDTO read(final String projectSlug, final UUID sprintId) {
        try {
            return service.read(projectSlug, sprintId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
