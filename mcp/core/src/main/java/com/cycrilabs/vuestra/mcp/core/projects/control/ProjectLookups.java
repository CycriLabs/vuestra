package com.cycrilabs.vuestra.mcp.core.projects.control;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectMilestonesQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectSprintsQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectsQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.WorkflowsQueryService;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestonesRequestDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintsRequestDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowStateDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowTransitionDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Reads a project and the entities the issue tools resolve by name within it.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class ProjectLookups {
    private static final int MAX_ENTRIES = 200;

    private final ProjectsQueryService projectsQueryService;
    private final WorkflowsQueryService workflowsQueryService;
    private final ProjectMilestonesQueryService milestonesQueryService;
    private final ProjectSprintsQueryService sprintsQueryService;

    public ProjectDTO project(final String slug) throws DataNotFoundException {
        return projectsQueryService.read(slug);
    }

    /**
     * @return the workflow states of the project in workflow order; none without workflow
     */
    public List<WorkflowStateDTO> states(final ProjectDTO project) throws DataNotFoundException {
        if (project.getWorkflowId() == null) {
            return List.of();
        }
        return workflowsQueryService.read(project.getWorkflowId()).getStates().stream()
                .sorted(Comparator.comparing(WorkflowStateDTO::getPosition,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    /**
     * @return the transitions the workflow of the project allows from the given state
     */
    public List<WorkflowTransitionDTO> transitions(final ProjectDTO project, final UUID stateId)
            throws DataNotFoundException {
        return workflowsQueryService.getValidTransitions(project.getWorkflowId(), stateId)
                .getData();
    }

    public List<MilestoneDTO> milestones(final String slug) {
        return milestonesQueryService.read(slug,
                MilestonesRequestDTO.builder().top(MAX_ENTRIES).build()).getData();
    }

    public List<SprintDTO> sprints(final String slug) throws DataNotFoundException {
        return sprintsQueryService.read(slug, SprintsRequestDTO.builder().top(MAX_ENTRIES).build())
                .getData();
    }
}
