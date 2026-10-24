package com.cycrilabs.vuestra.projects.web;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.client.rest.Resources;
import com.cycrilabs.vuestra.projects.client.rest.issues.boundary.IssueRelationshipsResource;
import com.cycrilabs.vuestra.projects.client.rest.issues.boundary.IssuesResource;
import com.cycrilabs.vuestra.projects.client.rest.issues.boundary.ProjectIssueRevisionsResource;
import com.cycrilabs.vuestra.projects.client.rest.issues.boundary.ProjectIssuesResource;
import com.cycrilabs.vuestra.projects.client.rest.kanban.boundary.ProjectKanbanBoardsResource;
import com.cycrilabs.vuestra.projects.client.rest.milestones.boundary.ProjectMilestonesResource;
import com.cycrilabs.vuestra.projects.client.rest.projects.boundary.ProjectsResource;
import com.cycrilabs.vuestra.projects.client.rest.sprints.boundary.ProjectSprintsResource;
import com.cycrilabs.vuestra.projects.client.rest.workflows.boundary.WorkflowsResource;

@RequiredArgsConstructor
@RequestScoped
public class ResourcesImpl implements Resources {
    private final ProjectsResource projectsResource;
    private final IssuesResource issuesResource;
    private final WorkflowsResource workflowsResource;
    private final ProjectIssuesResource projectIssuesResource;
    private final ProjectIssueRevisionsResource projectIssueRevisionsResource;
    private final ProjectMilestonesResource projectMilestonesResource;
    private final IssueRelationshipsResource issueRelationshipsResource;
    private final ProjectKanbanBoardsResource projectKanbanBoardsResource;
    private final ProjectSprintsResource projectSprintsResource;

    @Override
    public ProjectsResource projects() {
        return projectsResource;
    }

    @Override
    public IssuesResource issues() {
        return issuesResource;
    }

    @Override
    public WorkflowsResource workflows() {
        return workflowsResource;
    }

    @Override
    public ProjectIssuesResource projectIssues() {
        return projectIssuesResource;
    }

    @Override
    public ProjectIssueRevisionsResource projectIssueRevisions() {
        return projectIssueRevisionsResource;
    }

    @Override
    public ProjectMilestonesResource projectMilestones() {
        return projectMilestonesResource;
    }

    @Override
    public IssueRelationshipsResource issueRelationships() {
        return issueRelationshipsResource;
    }

    @Override
    public ProjectKanbanBoardsResource projectKanbanBoards() {
        return projectKanbanBoardsResource;
    }

    @Override
    public ProjectSprintsResource projectSprints() {
        return projectSprintsResource;
    }
}
