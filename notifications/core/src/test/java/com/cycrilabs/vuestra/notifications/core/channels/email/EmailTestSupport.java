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
                UUID.randomUUID(), Map.ofEntries(
                        Map.entry("organization", "Cycrilabs <GmbH>"),
                        Map.entry("floorPlan", "HQ 2nd floor"),
                        Map.entry("desk", "A-12"),
                        Map.entry("date", "2026-11-10"),
                        Map.entry("slot", "MORNING"),
                        // changes
                        Map.entry("previousDesk", "B-3"),
                        Map.entry("previousFloorPlan", "HQ 1st floor"),
                        Map.entry("previousDate", "2026-11-09"),
                        Map.entry("previousSlot", "FULL_DAY"),
                        // series
                        Map.entry("startDate", "2026-11-10"),
                        Map.entry("endDate", "2026-12-15"),
                        Map.entry("frequency", "WEEKLY"),
                        Map.entry("interval", "2"),
                        Map.entry("weekdays", "TUESDAY,THURSDAY"),
                        Map.entry("bookedCount", "10"),
                        Map.entry("skippedDates", "2026-11-12,2026-11-24"),
                        Map.entry("cancelledCount", "4")));
    }
}
