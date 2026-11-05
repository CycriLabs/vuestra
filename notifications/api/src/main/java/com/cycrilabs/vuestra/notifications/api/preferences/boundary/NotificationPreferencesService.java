package com.cycrilabs.vuestra.notifications.api.preferences.boundary;

import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.notifications.api.preferences.entity.InvalidNotificationPreferenceException;
import com.cycrilabs.vuestra.notifications.api.preferences.entity.NotificationPreferenceDTO;

/**
 * Lets persons opt out of notification types per channel. A person receives every type through
 * every available channel unless they opted out.
 */
public interface NotificationPreferencesService {
    /**
     * The preference of the person for each notification type and available channel, ordered by
     * type and channel.
     */
    List<NotificationPreferenceDTO> read(UUID personId);

    /**
     * @throws InvalidNotificationPreferenceException if a preference names a channel that is not
     *         available or the same type and channel are listed twice
     */
    void validate(List<NotificationPreferenceDTO> preferences);

    /**
     * Stores the listed preferences of the person; preferences that are not listed stay as they
     * are.
     *
     * @throws InvalidNotificationPreferenceException see {@link #validate(List)}
     */
    void update(UUID personId, List<NotificationPreferenceDTO> preferences);
}
