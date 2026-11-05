package com.cycrilabs.vuestra.notifications.core.channels.control;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

/**
 * Selects the {@link NotificationChannel channels} among all channel beans.
 */
@ApplicationScoped
public class NotificationChannels {
    private final Instance<NotificationChannel> channels;

    @Inject
    public NotificationChannels(@Any final Instance<NotificationChannel> channels) {
        this.channels = channels;
    }

    /**
     * The {@link NotificationChannel#isAvailable() available} channels.
     */
    public List<NotificationChannel> available() {
        return available(channels.stream());
    }

    /**
     * The channel of the id; empty if no channel has the id or the channel is not available.
     */
    public Optional<NotificationChannel> find(final String id) {
        return find(id, channels.stream());
    }

    static List<NotificationChannel> available(final Stream<NotificationChannel> channels) {
        return channels.filter(NotificationChannel::isAvailable).toList();
    }

    static Optional<NotificationChannel> find(final String id,
            final Stream<NotificationChannel> channels) {
        return channels.filter(channel -> channel.id().equals(id))
                .filter(NotificationChannel::isAvailable)
                .findFirst();
    }
}
