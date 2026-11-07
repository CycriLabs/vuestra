package com.cycrilabs.vuestra.notifications.core.notifications.control;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notifications.api.notifications.boundary.NotificationsService;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.CreateNotificationDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationRecipientDTO;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationChannel;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationChannels;
import com.cycrilabs.vuestra.notifications.core.notifications.boundary.NotificationsRepository;
import com.cycrilabs.vuestra.notifications.core.notifications.entity.Notification;
import com.cycrilabs.vuestra.notifications.core.notifications.entity.NotificationStatus;
import com.cycrilabs.vuestra.notifications.core.preferences.boundary.NotificationPreferencesRepository;

import io.quarkus.logging.Log;

/**
 * Stores notifications in the outbox, from which
 * {@link com.cycrilabs.vuestra.notifications.core.notifications.job.NotificationDispatchJob} sends
 * them. Joins the transaction of the caller, so the notifications are only stored if the business
 * change is.
 */
@RequiredArgsConstructor
@ApplicationScoped
@Transactional
public class NotificationsServiceImpl implements NotificationsService {
    private final NotificationsRepository repository;
    private final NotificationChannels channels;
    private final NotificationPreferencesRepository preferencesRepository;

    @Override
    public void enqueue(final CreateNotificationDTO notification) {
        final Set<String> disabledChannels = preferencesRepository.findDisabledChannels(
                notification.getRecipient().getPersonId(), notification.getType());
        final List<Notification> entities = notifications(notification, channels.available(),
                disabledChannels, Instant.now());
        if (entities.isEmpty()) {
            Log.debugf("No channel reaches person %s for notification %s or the person opted out",
                    notification.getRecipient().getPersonId(), notification.getType());
        }
        entities.forEach(repository::persist);
    }

    /**
     * One pending notification per channel that can reach the recipient and the recipient did
     * not opt out of, due immediately.
     */
    static List<Notification> notifications(final CreateNotificationDTO notification,
            final List<NotificationChannel> channels, final Set<String> disabledChannels,
            final Instant now) {
        final NotificationRecipientDTO recipient = notification.getRecipient();
        return channels.stream()
                .filter(channel -> !disabledChannels.contains(channel.id()))
                .filter(channel -> channel.canReach(recipient))
                .map(channel -> {
                    final Notification entity = new Notification();
                    entity.setType(notification.getType());
                    entity.setChannel(channel.id());
                    entity.setRecipientPersonId(recipient.getPersonId());
                    entity.setRecipientEmail(recipient.getEmail());
                    entity.setRecipientName(recipient.getName());
                    entity.setOrganizationId(notification.getOrganizationId());
                    entity.setParams(new HashMap<>(notification.getParams()));
                    entity.setAttachments(new ArrayList<>(notification.getAttachments()));
                    entity.setStatus(NotificationStatus.PENDING);
                    entity.setNextAttemptAt(now);
                    return entity;
                })
                .toList();
    }
}
