package com.cycrilabs.vuestra.projects.api.issues.boundary;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.RankIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.UpdateIssueDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ProjectIssuesService {
    IssueDTO read(@NotNull String projectSlug, @NotNull String businessId)
            throws DataNotFoundException;

    ListDTO<IssueDTO> read(@NotNull String projectSlug, IssuesRequestDTO build);

    IssueDTO create(@NotNull String projectSlug, @NotNull CreateIssueDTO issue)
            throws DataNotFoundException;

    ListDTO<IssueDTO> readChildren(@NotNull String projectSlug, @NotNull String businessId,
            PageRequestDTO requestParams) throws DataNotFoundException;

    IssueDTO readParent(@NotNull String projectSlug, @NotNull String businessId)
            throws DataNotFoundException;

    void delete(@NotNull String projectSlug, @NotNull String businessId)
            throws DataNotFoundException;

    void update(@NotNull String projectSlug, @NotNull String businessId,
            @NotNull UpdateIssueDTO issue) throws DataNotFoundException;

    /**
     * Moves the issue directly before or after another issue of the project by changing its rank
     * only. Invalid requests raise an
     * {@link com.cycrilabs.vuestra.projects.api.issues.entity.InvalidIssueRankException}.
     */
    void rank(@NotNull String projectSlug, @NotNull String businessId,
            @NotNull RankIssueDTO payload) throws DataNotFoundException;
}
