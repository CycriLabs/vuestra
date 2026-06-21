package com.cycrilabs.vuestra.projects.core.issues.control;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.api.issues.boundary.IssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.core.issues.boundary.IssuesRepository;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.milestones.boundary.MilestoneRepository;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class IssuesServiceImpl implements IssuesService {
    private final IssuesRepository repository;
    private final IssueMapper mapper;
    private final MilestoneRepository milestoneRepository;

    @Override
    public ListDTO<IssueDTO> read(@NotNull final IssuesRequestDTO requestParams) {
        final List<IssueDTO> issues = repository.findByFilter(requestParams)
                .map(mapper::toDTO)
                .toList();
        final Long issuesCount = repository.countByFilter(requestParams);
        return new ListDTO<>(issues, issuesCount);
    }

    @Override
    public IssueDTO read(final UUID id) throws DataNotFoundException {
        final Issue issue = repository.findById(id);
        return mapper.toDTO(issue);
    }

    @Override
    public void bulkDelete(final BulkDeleteIssuesDTO bulkDeleteRequest) {
        repository.bulkDelete(bulkDeleteRequest.getIssueIds());
    }

    @Override
    public ListDTO<IssueDTO> readChildren(final UUID id,
            @NotNull final PageRequestDTO requestParams) throws DataNotFoundException {
        // Verify parent issue exists
        repository.findById(id);

        final IssuesRequestDTO updatedRequestParams = IssuesRequestDTO.builder()
                .top(requestParams.getTop())
                .skip(requestParams.getSkip())
                .sort(requestParams.getSort())
                .parents(Set.of(id))
                .build();
        final List<IssueDTO> childIssues = repository.findByFilter(updatedRequestParams)
                .map(mapper::toDTO)
                .toList();
        final Long childIssuesCount = repository.countByFilter(updatedRequestParams);
        return new ListDTO<>(childIssues, childIssuesCount);
    }
}
