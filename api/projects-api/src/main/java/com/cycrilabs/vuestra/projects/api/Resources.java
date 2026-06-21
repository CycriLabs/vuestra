package com.cycrilabs.vuestra.projects.api;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.projects.api.issues.boundary.IssueRelationshipsResource;
import com.cycrilabs.vuestra.projects.api.issues.boundary.IssuesResource;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssueRevisionsResource;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssuesResource;
import com.cycrilabs.vuestra.projects.api.kanban.boundary.ProjectKanbanBoardsResource;
import com.cycrilabs.vuestra.projects.api.milestones.boundary.ProjectMilestonesResource;
import com.cycrilabs.vuestra.projects.api.projects.boundary.ProjectsResource;
import com.cycrilabs.vuestra.projects.api.workflows.boundary.WorkflowsResource;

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
}
