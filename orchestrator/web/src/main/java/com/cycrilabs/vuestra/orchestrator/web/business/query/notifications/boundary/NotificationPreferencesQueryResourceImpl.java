package com.cycrilabs.vuestra.orchestrator.web.business.query.notifications.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notifications.api.preferences.entity.NotificationPreferenceDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notifications.boundary.NotificationPreferencesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notifications.boundary.NotificationPreferencesQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class NotificationPreferencesQueryResourceImpl
        implements NotificationPreferencesQueryResource {
    private final NotificationPreferencesQueryService service;

    @Override
    public ListDTO<NotificationPreferenceDTO> readMine() {
        return service.readMine();
    }
}
