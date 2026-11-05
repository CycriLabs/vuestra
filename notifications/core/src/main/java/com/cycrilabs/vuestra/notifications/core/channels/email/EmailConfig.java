package com.cycrilabs.vuestra.notifications.core.channels.email;

import java.util.Locale;
import java.util.Optional;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

/**
 * Email channel; the SMTP server is configured with {@code quarkus.mailer.*} and is the same for
 * the whole platform.
 */
@ConfigMapping(prefix = "vuestra.notifications.email")
public interface EmailConfig {
    /**
     * Whether notifications are sent by email; requires {@link #from()}.
     */
    @WithDefault("false")
    boolean enabled();

    /**
     * Sender of the emails, e.g. {@code Vuestra <noreply@example.com>}.
     */
    Optional<String> from();

    /**
     * Language of the emails, {@code de} or {@code en}.
     */
    @WithDefault("de")
    Locale locale();
}
