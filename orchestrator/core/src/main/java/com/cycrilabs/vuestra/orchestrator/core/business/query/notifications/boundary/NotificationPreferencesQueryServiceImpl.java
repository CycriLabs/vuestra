package com.cycrilabs.vuestra.orchestrator.core.business.query.notifications.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notifications.api.preferences.boundary.NotificationPreferencesService;
import com.cycrilabs.vuestra.notifications.api.preferences.entity.NotificationPreferenceDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notifications.boundary.NotificationPreferencesQueryService;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class NotificationPreferencesQueryServiceImpl implements NotificationPreferencesQueryService {
    private final NotificationPreferencesService service;
    private final AuthenticatedUser authenticatedUser;

    @Override
    public ListDTO<NotificationPreferenceDTO> readMine() {
        final String personId = authenticatedUser.getPersonId();
        final List<NotificationPreferenceDTO> preferences =
                personId == null ? List.of() : service.read(UUID.fromString(personId));
        return new ListDTO<>(preferences, Long.valueOf(preferences.size()));
    }
}
