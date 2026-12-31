package com.cycrilabs.vuestra.orchestrator.web.business.command;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.CommandResource;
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

@RequestScoped
@RequiredArgsConstructor
public class CommandResourceImpl implements CommandResource {
    private final AccessCommandResource accessResource;
    private final AccountingCommandResource accountingResource;
    private final AgentSessionsCommandResource agentSessionsResource;
    private final AiNexusCommandResource aiNexusResource;
    private final BatchesCommandResource batchesResource;
    private final BlogCommandResource blogResource;
    private final CalendarFeedCommandResource calendarFeedResource;
    private final ColleaguesCommandResource colleaguesResource;
    private final DeskBookingsCommandResource deskBookingsResource;
    private final DeskBookingSeriesCommandResource deskBookingSeriesResource;
    private final DocumentsCommandResource documentsResource;
    private final NotebooksCommandResource notebooksResource;
    private final NotesCommandResource notesResource;
    private final NotificationPreferencesCommandResource notificationPreferencesResource;
    private final OrganizationsCommandResource organizationsResource;
    private final PersonsCommandResource personsResource;
    private final ProjectsCommandResource projectsResource;
    private final TimeLogsCommandResource timeLogsResource;
    private final UserDashboardsCommandResource userDashboardsResource;

    @Override
    public AccessCommandResource access() {
        return accessResource;
    }

    @Override
    public AccountingCommandResource accounting() {
        return accountingResource;
    }

    @Override
    public AgentSessionsCommandResource agentSessions() {
        return agentSessionsResource;
    }

    @Override
    public AiNexusCommandResource aiNexus() {
        return aiNexusResource;
    }

    @Override
    public CalendarFeedCommandResource calendarFeed() {
        return calendarFeedResource;
    }

    @Override
    public ColleaguesCommandResource colleagues() {
        return colleaguesResource;
    }

    @Override
    public DeskBookingsCommandResource deskBookings() {
        return deskBookingsResource;
    }

    @Override
    public DeskBookingSeriesCommandResource deskBookingSeries() {
        return deskBookingSeriesResource;
    }

    @Override
    public DocumentsCommandResource documents() {
        return documentsResource;
    }

    @Override
    public BatchesCommandResource batches() {
        return batchesResource;
    }

    @Override
    public BlogCommandResource blog() {
        return blogResource;
    }

    @Override
    public NotebooksCommandResource notebooks() {
        return notebooksResource;
    }

    @Override
    public NotesCommandResource notes() {
        return notesResource;
    }

    @Override
    public NotificationPreferencesCommandResource notificationPreferences() {
        return notificationPreferencesResource;
    }

    @Override
    public OrganizationsCommandResource organizations() {
        return organizationsResource;
    }

    @Override
    public PersonsCommandResource persons() {
        return personsResource;
    }

    @Override
    public ProjectsCommandResource projects() {
        return projectsResource;
    }

    @Override
    public TimeLogsCommandResource timeLogs() {
        return timeLogsResource;
    }

    @Override
    public UserDashboardsCommandResource userDashboards() {
        return userDashboardsResource;
    }
}
