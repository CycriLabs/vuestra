package com.cycrilabs.vuestra.notifications.api.preferences.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Preferences to change; preferences that are not listed stay as they are.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateNotificationPreferencesDTO {
    @Valid
    @NotNull
    private List<@NotNull NotificationPreferenceDTO> preferences = new ArrayList<>();
}
