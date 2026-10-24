package com.cycrilabs.vuestra.projects.api.sprints.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.projects.api.sprints.entity.CompleteSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.CreateSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintCompletionDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintsRequestDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.StartSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.UpdateSprintDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Sprints of Scrum-enabled projects. Violated rules raise an
 * {@link com.cycrilabs.vuestra.projects.api.sprints.entity.InvalidSprintException}.
 */
public interface ProjectSprintsService {
    SprintDTO create(@NotNull String projectSlug, @NotNull CreateSprintDTO payload)
            throws DataNotFoundException;

    ListDTO<SprintDTO> read(@NotNull String projectSlug, @NotNull SprintsRequestDTO requestParams)
            throws DataNotFoundException;

    SprintDTO read(@NotNull String projectSlug, @NotNull UUID sprintId)
            throws DataNotFoundException;

    void update(@NotNull String projectSlug, @NotNull UUID sprintId,
            @NotNull UpdateSprintDTO payload) throws DataNotFoundException;

    void delete(@NotNull String projectSlug, @NotNull UUID sprintId) throws DataNotFoundException;

    /**
     * Starts a planned sprint with the given dates. A project has at most one active sprint.
     */
    SprintDTO start(@NotNull String projectSlug, @NotNull UUID sprintId,
            @NotNull StartSprintDTO payload) throws DataNotFoundException;

    /**
     * Completes the active sprint and moves its unfinished issues into a planned sprint or the
     * backlog. In validate only mode, nothing is changed and the summary shows what completing
     * the sprint would do.
     */
    SprintCompletionDTO complete(@NotNull String projectSlug, @NotNull UUID sprintId,
            @NotNull CompleteSprintDTO payload) throws DataNotFoundException;
}
