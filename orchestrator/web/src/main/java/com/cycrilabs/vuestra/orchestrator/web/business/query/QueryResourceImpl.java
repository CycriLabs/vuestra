package com.cycrilabs.vuestra.orchestrator.web.business.query;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.QueryResource;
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

@RequiredArgsConstructor
@RequestScoped
public class QueryResourceImpl implements QueryResource {
    private final AccessQueryResource accessResource;
    private final AccountingQueryResource accountingResource;
    private final AgentSessionsQueryResource agentSessionsResource;
    private final AttachmentsQueryResource attachmentsResource;
    private final BatchesQueryResource batchesResource;
    private final BlogQueryResource blogResource;
    private final CommentsQueryResource commentsResource;
    private final CalendarFeedQueryResource calendarFeedResource;
    private final ColleaguesQueryResource colleaguesResource;
    private final DeskBookingsQueryResource deskBookingsResource;
    private final DeskBookingSeriesQueryResource deskBookingSeriesResource;
    private final DocumentsQueryResource documentsResource;
    private final NotebooksQueryResource notebooksResource;
    private final NotesQueryResource notesResource;
    private final NotificationPreferencesQueryResource notificationPreferencesResource;
    private final OrganizationsQueryResource organizationsResource;
    private final PersonsQueryResource personsResource;
    private final ProfileQueryResource profileResource;
    private final ProjectsQueryResource projectsResource;
    private final TimeLogsQueryResource timeLogsResource;
    private final TimeLogsSummaryQueryResource timeLogsSummaryResource;
    private final UserDashboardsQueryResource userDashboardsResource;

    @Override
    public AccessQueryResource access() {
        return accessResource;
    }

    @Override
    public AccountingQueryResource accounting() {
        return accountingResource;
    }

    @Override
    public AgentSessionsQueryResource agentSessions() {
        return agentSessionsResource;
    }

    @Override
    public AttachmentsQueryResource attachments() {
        return attachmentsResource;
    }

    @Override
    public BatchesQueryResource batches() {
        return batchesResource;
    }

    @Override
    public BlogQueryResource blog() {
        return blogResource;
    }

    @Override
    public CommentsQueryResource comments() {
        return commentsResource;
    }

    @Override
    public CalendarFeedQueryResource calendarFeed() {
        return calendarFeedResource;
    }

    @Override
    public ColleaguesQueryResource colleagues() {
        return colleaguesResource;
    }

    @Override
    public DeskBookingsQueryResource deskBookings() {
        return deskBookingsResource;
    }

    @Override
    public DeskBookingSeriesQueryResource deskBookingSeries() {
        return deskBookingSeriesResource;
    }

    @Override
    public DocumentsQueryResource documents() {
        return documentsResource;
    }

    @Override
    public NotebooksQueryResource notebooks() {
        return notebooksResource;
    }

    @Override
    public NotesQueryResource notes() {
        return notesResource;
    }

    @Override
    public NotificationPreferencesQueryResource notificationPreferences() {
        return notificationPreferencesResource;
    }

    @Override
    public OrganizationsQueryResource organizations() {
        return organizationsResource;
    }

    @Override
    public PersonsQueryResource persons() {
        return personsResource;
    }

    @Override
    public ProfileQueryResource profile() {
        return profileResource;
    }

    @Override
    public ProjectsQueryResource projects() {
        return projectsResource;
    }

    @Override
    public TimeLogsQueryResource timeLogs() {
        return timeLogsResource;
    }

    @Override
    public TimeLogsSummaryQueryResource timeLogSummary() {
        return timeLogsSummaryResource;
    }

    @Override
    public UserDashboardsQueryResource userDashboards() {
        return userDashboardsResource;
    }
}
