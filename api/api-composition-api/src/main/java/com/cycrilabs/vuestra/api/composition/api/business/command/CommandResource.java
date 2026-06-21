package com.cycrilabs.vuestra.api.composition.api.business.command;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.api.composition.api.business.command.accounting.boundary.AccountingCommandResource;
import com.cycrilabs.vuestra.api.composition.api.business.command.ai.boundary.AiNexusCommandResource;
import com.cycrilabs.vuestra.api.composition.api.business.command.blog.boundary.BlogCommandResource;
import com.cycrilabs.vuestra.api.composition.api.business.command.documents.boundary.DocumentsCommandResource;
import com.cycrilabs.vuestra.api.composition.api.business.command.persons.boundary.PersonsCommandResource;
import com.cycrilabs.vuestra.api.composition.api.business.command.profile.boundary.UserDashboardsCommandResource;
import com.cycrilabs.vuestra.api.composition.api.business.command.projects.boundary.ProjectsCommandResource;
import com.cycrilabs.vuestra.api.composition.api.business.command.timelogs.boundary.TimeLogsCommandResource;

public interface CommandResource {
    @Path("accounting")
    AccountingCommandResource accounting();

    @Path("ai-nexus")
    AiNexusCommandResource aiNexus();

    @Path("documents")
    DocumentsCommandResource documents();

    @Path("blog")
    BlogCommandResource blog();

    @Path("persons")
    PersonsCommandResource persons();

    @Path("projects")
    ProjectsCommandResource projects();

    @Path("time-logs")
    TimeLogsCommandResource timeLogs();

    @Path("user-dashboards")
    UserDashboardsCommandResource userDashboards();
}
