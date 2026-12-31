package com.cycrilabs.vuestra.orchestrator.client.rest.business.query;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.access.boundary.AccessQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.AccountingQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.boundary.AgentSessionsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.attachments.boundary.AttachmentsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.batches.boundary.BatchesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.blog.boundary.BlogQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.comments.boundary.CommentsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.documents.boundary.DocumentsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.CalendarFeedQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.ColleaguesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskBookingSeriesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskBookingsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notebooks.boundary.NotebooksQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notes.boundary.NotesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notifications.boundary.NotificationPreferencesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.organizations.boundary.OrganizationsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.persons.boundary.PersonsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.profile.boundary.ProfileQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.profile.boundary.UserDashboardsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.ProjectsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.timelogs.boundary.TimeLogsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.timelogs.boundary.TimeLogsSummaryQueryResource;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface QueryResource {
    @Path("access")
    AccessQueryResource access();

    @Path("accounting")
    AccountingQueryResource accounting();

    @Path("agent-sessions")
    AgentSessionsQueryResource agentSessions();

    @Path("attachments")
    AttachmentsQueryResource attachments();

    @Path("batches")
    BatchesQueryResource batches();

    @Path("blog")
    BlogQueryResource blog();

    @Path("comments")
    CommentsQueryResource comments();

    @Path("calendar-feed")
    CalendarFeedQueryResource calendarFeed();

    @Path("colleagues")
    ColleaguesQueryResource colleagues();

    @Path("desk-bookings")
    DeskBookingsQueryResource deskBookings();

    @Path("desk-booking-series")
    DeskBookingSeriesQueryResource deskBookingSeries();

    @Path("documents")
    DocumentsQueryResource documents();

    @Path("notebooks")
    NotebooksQueryResource notebooks();

    @Path("notes")
    NotesQueryResource notes();

    @Path("notification-preferences")
    NotificationPreferencesQueryResource notificationPreferences();

    @Path("organizations")
    OrganizationsQueryResource organizations();

    @Path("persons")
    PersonsQueryResource persons();

    @Path("profile")
    ProfileQueryResource profile();

    @Path("projects")
    ProjectsQueryResource projects();

    @Path("time-logs")
    TimeLogsQueryResource timeLogs();

    @Path("time-logs-summary")
    TimeLogsSummaryQueryResource timeLogSummary();

    @Path("user-dashboards")
    UserDashboardsQueryResource userDashboards();
}
