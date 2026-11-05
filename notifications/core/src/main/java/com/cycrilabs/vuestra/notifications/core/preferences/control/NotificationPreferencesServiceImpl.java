package com.cycrilabs.vuestra.notifications.core.preferences.control;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;
import com.cycrilabs.vuestra.notifications.api.preferences.boundary.NotificationPreferencesService;
import com.cycrilabs.vuestra.notifications.api.preferences.entity.InvalidNotificationPreferenceException;
import com.cycrilabs.vuestra.notifications.api.preferences.entity.NotificationPreferenceDTO;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationChannel;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationChannels;
import com.cycrilabs.vuestra.notifications.core.preferences.boundary.NotificationPreferencesRepository;
import com.cycrilabs.vuestra.notifications.core.preferences.entity.NotificationPreference;

/**
 * Validation errors do not roll back the transaction of the caller: a process validates in the
 * same transaction it reports the error from, and nothing is written before the validation.
 */
@RequiredArgsConstructor
@ApplicationScoped
@Transactional(dontRollbackOn = InvalidNotificationPreferenceException.class)
public class NotificationPreferencesServiceImpl implements NotificationPreferencesService {
    private final NotificationPreferencesRepository repository;
    private final NotificationChannels channels;

    @Override
    public List<NotificationPreferenceDTO> read(final UUID personId) {
        return preferences(channelIds(), repository.findByPerson(personId));
    }

    @Override
    public void validate(final List<NotificationPreferenceDTO> preferences) {
        validate(preferences, new HashSet<>(channelIds()));
    }

    @Override
    public void update(final UUID personId, final List<NotificationPreferenceDTO> preferences) {
        validate(preferences);
        final Map<Key, NotificationPreference> stored = repository.findByPerson(personId)
                .stream()
                .collect(Collectors.toMap(Key::of, Function.identity()));
        for (final NotificationPreferenceDTO preference : preferences) {
            final NotificationPreference entity = stored.get(Key.of(preference));
            if (entity != null) {
                entity.setEnabled(preference.isEnabled());
            } else {
                final NotificationPreference created = new NotificationPreference();
                created.setPersonId(personId);
                created.setType(preference.getType());
                created.setChannel(preference.getChannel());
                created.setEnabled(preference.isEnabled());
                repository.persist(created);
            }
        }
    }

    private List<String> channelIds() {
        return channels.available().stream().map(NotificationChannel::id).sorted().toList();
    }

    /**
     * The preference for each type and channel; enabled unless stored otherwise.
     */
    static List<NotificationPreferenceDTO> preferences(final List<String> channelIds,
            final Collection<NotificationPreference> stored) {
        final Map<Key, Boolean> enabled = stored.stream()
                .collect(Collectors.toMap(Key::of, NotificationPreference::isEnabled));
        final List<NotificationPreferenceDTO> result = new ArrayList<>();
        for (final NotificationType type : NotificationType.values()) {
            for (final String channel : channelIds) {
                result.add(new NotificationPreferenceDTO(type, channel,
                        enabled.getOrDefault(new Key(type, channel), Boolean.TRUE)
                                .booleanValue()));
            }
        }
        return result;
    }

    static void validate(final List<NotificationPreferenceDTO> preferences,
            final Set<String> channelIds) {
        final Set<Key> seen = new HashSet<>();
        for (final NotificationPreferenceDTO preference : preferences) {
            if (!channelIds.contains(preference.getChannel())) {
                throw new InvalidNotificationPreferenceException(
                        "The notification channel " + preference.getChannel()
                                + " is not available");
            }
            if (!seen.add(Key.of(preference))) {
                throw new InvalidNotificationPreferenceException("The preference for "
                        + preference.getType() + " through " + preference.getChannel()
                        + " is listed twice");
            }
        }
    }

    private record Key(NotificationType type, String channel) {
        static Key of(final NotificationPreference preference) {
            return new Key(preference.getType(), preference.getChannel());
        }

        static Key of(final NotificationPreferenceDTO preference) {
            return new Key(preference.getType(), preference.getChannel());
        }
    }
}
