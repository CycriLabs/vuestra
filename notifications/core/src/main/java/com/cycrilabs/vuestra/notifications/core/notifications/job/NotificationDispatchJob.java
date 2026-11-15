package com.cycrilabs.vuestra.notifications.core.notifications.job;

import java.time.Instant;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationChannels;
import com.cycrilabs.vuestra.notifications.core.notifications.boundary.NotificationsRepository;
import com.cycrilabs.vuestra.notifications.core.notifications.control.NotificationDelivery;
import com.cycrilabs.vuestra.notifications.core.notifications.control.NotificationsConfig;
import com.cycrilabs.vuestra.notifications.core.notifications.entity.Notification;

import io.quarkus.scheduler.Scheduled;

/**
 * Sends the due notifications of the outbox. A notification is sent at least once: if the
 * transaction fails after a channel sent it, it is sent again.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class NotificationDispatchJob {
    private final NotificationsRepository repository;
    private final NotificationChannels channels;
    private final NotificationDelivery delivery;
    private final NotificationsConfig config;

    @Transactional
    @Scheduled(every = "${vuestra.notifications.dispatch-interval:10S}", delayed = "30S",
            concurrentExecution = Scheduled.ConcurrentExecution.SKIP,
            executeWith = Scheduled.SIMPLE)
    void dispatch() {
        final Instant now = Instant.now();
        final List<Notification> due = repository.lockDue(now, config.batchSize());
        for (final Notification notification : due) {
            delivery.deliver(notification, channels.find(notification.getChannel()), now);
        }
    }
}
