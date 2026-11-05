package com.cycrilabs.vuestra.orchestrator.api.business.command.notifications.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.notifications.api.preferences.entity.UpdateNotificationPreferencesDTO;

public interface NotificationPreferencesCommandService {
    ProcessResponseDTO<Void> updateMine(
            @NotNull @Valid final ProcessRequestDTO<UpdateNotificationPreferencesDTO> request);
}
