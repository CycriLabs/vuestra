package com.cycrilabs.vuestra.orchestrator.web.business.command.notifications.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.notifications.api.preferences.entity.UpdateNotificationPreferencesDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.notifications.boundary.NotificationPreferencesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.notifications.boundary.NotificationPreferencesCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class NotificationPreferencesCommandResourceImpl
        implements NotificationPreferencesCommandResource {
    private final NotificationPreferencesCommandService service;

    @Override
    public ProcessResponseDTO<Void> updateMine(
            final ProcessRequestDTO<UpdateNotificationPreferencesDTO> request) {
        return service.updateMine(request);
    }
}
