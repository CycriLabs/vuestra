package com.cycrilabs.vuestra.projects.client.rest;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.projects.client.rest.issues.boundary.IssueRelationshipsResource;
import com.cycrilabs.vuestra.projects.client.rest.issues.boundary.IssuesResource;
import com.cycrilabs.vuestra.projects.client.rest.issues.boundary.ProjectIssueRevisionsResource;
import com.cycrilabs.vuestra.projects.client.rest.issues.boundary.ProjectIssuesResource;
import com.cycrilabs.vuestra.projects.client.rest.kanban.boundary.ProjectKanbanBoardsResource;
import com.cycrilabs.vuestra.projects.client.rest.milestones.boundary.ProjectMilestonesResource;
import com.cycrilabs.vuestra.projects.client.rest.projects.boundary.ProjectsResource;
import com.cycrilabs.vuestra.projects.client.rest.sprints.boundary.ProjectSprintsResource;
import com.cycrilabs.vuestra.projects.client.rest.workflows.boundary.WorkflowsResource;

@Path("/")
public interface Resources {
    @Path("projects")
    ProjectsResource projects();

    @Path("issues")
    IssuesResource issues();

    @Path("workflows")
    WorkflowsResource workflows();

    @Path("projects/{projectSlug}/issues")
    ProjectIssuesResource projectIssues();

    @Path("projects/{projectSlug}/issues/{businessId}/revisions")
    ProjectIssueRevisionsResource projectIssueRevisions();

    @Path("projects/{projectSlug}/milestones")
    ProjectMilestonesResource projectMilestones();

    @Path("projects/{projectSlug}/issues/{businessId}/relationships")
    IssueRelationshipsResource issueRelationships();

    @Path("projects/{projectSlug}/kanban-boards")
    ProjectKanbanBoardsResource projectKanbanBoards();

    @Path("projects/{projectSlug}/sprints")
    ProjectSprintsResource projectSprints();
}
