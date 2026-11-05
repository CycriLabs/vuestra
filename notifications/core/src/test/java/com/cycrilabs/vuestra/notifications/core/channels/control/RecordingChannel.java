package com.cycrilabs.vuestra.notifications.core.channels.control;

import java.util.ArrayList;
import java.util.List;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationRecipientDTO;

/**
 * Channel for tests that records the sent messages; it reaches only recipients with an email if
 * {@link #needsEmail} is set and fails with {@link #failure} if one is set.
 */
public class RecordingChannel implements NotificationChannel {
    public final List<NotificationMessage> sent = new ArrayList<>();
    private final String id;
    public boolean available = true;
    public boolean needsEmail;
    public RuntimeException failure;

    public RecordingChannel(final String id) {
        this.id = id;
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public boolean canReach(final NotificationRecipientDTO recipient) {
        return !needsEmail || recipient.getEmail() != null;
    }

    @Override
    public void send(final NotificationMessage message) {
        if (failure != null) {
            throw failure;
        }
        sent.add(message);
    }
}
