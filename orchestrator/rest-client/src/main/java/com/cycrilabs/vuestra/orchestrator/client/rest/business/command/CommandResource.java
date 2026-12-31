package com.cycrilabs.vuestra.orchestrator.client.rest.business.command;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.access.boundary.AccessCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.AccountingCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.agentsessions.boundary.AgentSessionsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.ai.boundary.AiNexusCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.batches.boundary.BatchesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.blog.boundary.BlogCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.documents.boundary.DocumentsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.CalendarFeedCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.ColleaguesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.DeskBookingSeriesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.DeskBookingsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.notebooks.boundary.NotebooksCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.notes.boundary.NotesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.notifications.boundary.NotificationPreferencesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.organizations.boundary.OrganizationsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.persons.boundary.PersonsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.profile.boundary.UserDashboardsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.timelogs.boundary.TimeLogsCommandResource;

public interface CommandResource {
    @Path("access")
    AccessCommandResource access();

    @Path("accounting")
    AccountingCommandResource accounting();

    @Path("agent-sessions")
    AgentSessionsCommandResource agentSessions();

    @Path("ai-nexus")
    AiNexusCommandResource aiNexus();

    @Path("calendar-feed")
    CalendarFeedCommandResource calendarFeed();

    @Path("colleagues")
    ColleaguesCommandResource colleagues();

    @Path("desk-bookings")
    DeskBookingsCommandResource deskBookings();

    @Path("desk-booking-series")
    DeskBookingSeriesCommandResource deskBookingSeries();

    @Path("documents")
    DocumentsCommandResource documents();

    @Path("batches")
    BatchesCommandResource batches();

    @Path("blog")
    BlogCommandResource blog();

    @Path("notebooks")
    NotebooksCommandResource notebooks();

    @Path("notes")
    NotesCommandResource notes();

    @Path("notification-preferences")
    NotificationPreferencesCommandResource notificationPreferences();

    @Path("organizations")
    OrganizationsCommandResource organizations();

    @Path("persons")
    PersonsCommandResource persons();

    @Path("projects")
    ProjectsCommandResource projects();

    @Path("time-logs")
    TimeLogsCommandResource timeLogs();

    @Path("user-dashboards")
    UserDashboardsCommandResource userDashboards();
}
