package com.cycrilabs.vuestra.projects.core.issues.control;

import java.util.List;

import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssueRevisionsService;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRevisionDTO;
import com.cycrilabs.vuestra.projects.core.issues.boundary.ProjectIssueRevisionsRepository;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectIssueRevisionsServiceImpl implements ProjectIssueRevisionsService {
    private final ProjectIssueRevisionsRepository repository;
    private final IssueRevisionMapper mapper;

    @Override
    public ListDTO<IssueRevisionDTO> read(@NotNull final String projectSlug,
            @NotNull final String businessId,
            @NotNull final PageRequestDTO pageRequest) {
        try {
            final List<IssueRevisionDTO> data = repository.read(projectSlug, businessId)
                    .map(mapper::toDTO)
                    .toList();
            return new ListDTO<>(data, Long.valueOf(data.size()));
        } catch (final DataNotFoundException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
