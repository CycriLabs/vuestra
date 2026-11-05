package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notifications.boundary;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.notifications.api.preferences.entity.NotificationPreferenceDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface NotificationPreferencesQueryResource {
    /**
     * Get the notification preferences of the current person: one per notification type and
     * available channel, enabled unless the person opted out.
     *
     * @return The preferences ordered by type and channel
     */
    @GET
    @Path("mine")
    ListDTO<NotificationPreferenceDTO> readMine();
}
