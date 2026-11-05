package com.cycrilabs.vuestra.notifications.api.preferences.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;

/**
 * Whether a person receives notifications of a type through a channel.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationPreferenceDTO {
    @NotNull
    private NotificationType type;
    /**
     * Id of the channel, e.g. {@code email}.
     */
    @NotBlank
    @Size(max = 255)
    private String channel;
    private boolean enabled;
}
