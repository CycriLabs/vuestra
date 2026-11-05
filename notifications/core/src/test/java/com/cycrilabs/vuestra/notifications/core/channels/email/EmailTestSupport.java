package com.cycrilabs.vuestra.notifications.core.channels.email;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationRecipientDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationMessage;

import io.quarkus.qute.Engine;
import io.quarkus.qute.HtmlEscaper;

final class EmailTestSupport {
    private EmailTestSupport() {
    }

    /**
     * Engine configured like the one of Quarkus: strict rendering and escaped HTML.
     */
    static Engine engine() {
        return Engine.builder()
                .addDefaults()
                .addResultMapper(new HtmlEscaper(List.of("text/html")))
                .strictRendering(true)
                .build();
    }

    static NotificationMessage deskBooking(final NotificationType type, final String name) {
        return new NotificationMessage(UUID.randomUUID(), type,
                new NotificationRecipientDTO(UUID.randomUUID(), "alice@example.com", name),
                UUID.randomUUID(), Map.of(
                        "organization", "Cycrilabs <GmbH>",
                        "floorPlan", "HQ 2nd floor",
                        "desk", "A-12",
                        "date", "2026-11-10",
                        "slot", "MORNING"));
    }
}
