package com.cycrilabs.vuestra.orchestrator.core.business.command.notifications.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.notifications.api.preferences.entity.UpdateNotificationPreferencesDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.notifications.boundary.NotificationPreferencesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notifications.control.UpdateNotificationPreferencesProcess;

@RequiredArgsConstructor
@RequestScoped
public class NotificationPreferencesCommandServiceImpl
        implements NotificationPreferencesCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<Void> updateMine(
            final ProcessRequestDTO<UpdateNotificationPreferencesDTO> request) {
        return processStarter.startProcess(UpdateNotificationPreferencesProcess.class, request);
    }
}
