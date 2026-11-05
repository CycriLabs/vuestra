package com.cycrilabs.vuestra.notifications.core.notifications.control;

import java.time.Duration;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.notifications")
public interface NotificationsConfig {
    /**
     * Interval in which pending notifications are sent; read by the schedule of
     * {@link com.cycrilabs.vuestra.notifications.core.notifications.job.NotificationDispatchJob}.
     */
    @WithDefault("10S")
    Duration dispatchInterval();

    /**
     * Maximum number of notifications sent in one run.
     */
    @WithDefault("20")
    int batchSize();

    /**
     * Number of attempts to send a notification before it is given up.
     */
    @WithDefault("5")
    int maxAttempts();

    /**
     * Delay before the second attempt; it doubles with each further attempt up to
     * {@link #maxRetryDelay()}.
     */
    @WithDefault("1M")
    Duration retryDelay();

    @WithDefault("1H")
    Duration maxRetryDelay();
}
