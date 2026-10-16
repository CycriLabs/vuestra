package com.cycrilabs.vuestra.orchestrator.web.business.command.projects.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.CreateProjectPayloadDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.IssueRelationshipsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.IssuesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectIssueCommentsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectIssuesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectKanbanBoardsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectMilestonesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.WorkflowsCommandResource;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;

@RequiredArgsConstructor
@RequestScoped
public class ProjectsCommandResourceImpl implements ProjectsCommandResource {
    private final ProjectIssuesCommandResource projectIssuesResource;
    private final ProjectIssueCommentsCommandResource projectIssueCommentsResource;
    private final ProjectMilestonesCommandResource projectMilestoneCommentsResource;
    private final ProjectKanbanBoardsCommandResource projectKanbanBoardsResource;
    private final IssuesCommandResource issuesResource;
    private final IssueRelationshipsCommandResource issueRelationshipsResource;
    private final WorkflowsCommandResource workflowsCommandResource;
    private final ProjectsCommandService service;

    @Override
    public ProcessResponseDTO<Void> create(
            final ProcessRequestDTO<CreateProjectPayloadDTO> request) {
        return service.create(request);
    }

    @Override
    public ProcessResponseDTO<String> update(final String slug,
            final ProcessRequestDTO<UpdateProjectDTO> request) {
        return service.update(slug, request);
    }

    @Override
    public ProcessResponseDTO<String> delete(final String slug) {
        return service.delete(slug);
    }

    @Override
    public ProjectIssuesCommandResource projectIssues() {
        return projectIssuesResource;
    }

    @Override
    public IssueRelationshipsCommandResource issueRelationships() {
        return issueRelationshipsResource;
    }

    @Override
    public ProjectIssueCommentsCommandResource projectIssueComments() {
        return projectIssueCommentsResource;
    }

    @Override
    public ProjectMilestonesCommandResource projectMilestones() {
        return projectMilestoneCommentsResource;
    }

    @Override
    public ProjectKanbanBoardsCommandResource projectKanbanBoards() {
        return projectKanbanBoardsResource;
    }

    @Override
    public IssuesCommandResource issues() {
        return issuesResource;
    }

    @Override
    public WorkflowsCommandResource workflows() {
        return workflowsCommandResource;
    }
}
