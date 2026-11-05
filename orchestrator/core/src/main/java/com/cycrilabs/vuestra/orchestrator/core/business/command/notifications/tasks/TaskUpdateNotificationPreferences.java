package com.cycrilabs.vuestra.orchestrator.core.business.command.notifications.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notifications.api.preferences.boundary.NotificationPreferencesService;
import com.cycrilabs.vuestra.notifications.api.preferences.entity.InvalidNotificationPreferenceException;
import com.cycrilabs.vuestra.notifications.api.preferences.entity.UpdateNotificationPreferencesDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Stores the notification preferences of the current person.
 */
@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateNotificationPreferences extends ServiceTask {
    private final NotificationPreferencesService preferencesService;
    private final AuthenticatedUser authenticatedUser;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UpdateNotificationPreferencesDTO payload =
                generalVariableAccessor.getPayload(UpdateNotificationPreferencesDTO.class);
        final String personId = authenticatedUser.getPersonId();

        try {
            if (validateOnly) {
                final List<APIErrorDetailDTO> validationResult =
                        beanValidationService.validate(payload);
                if (!validationResult.isEmpty()) {
                    throw new ProcessValidationError(validationResult);
                }
                if (personId == null) {
                    throw new ProcessValidationError("No person is connected to the login.");
                }
                preferencesService.validate(payload.getPreferences());
            } else {
                preferencesService.update(UUID.fromString(personId), payload.getPreferences());
            }
        } catch (final InvalidNotificationPreferenceException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
