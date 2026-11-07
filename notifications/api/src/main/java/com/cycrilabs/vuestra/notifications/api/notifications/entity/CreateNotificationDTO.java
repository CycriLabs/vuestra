package com.cycrilabs.vuestra.notifications.api.notifications.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request to notify a person about an event.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreateNotificationDTO {
    @NotNull
    private NotificationType type;
    @Valid
    @NotNull
    private NotificationRecipientDTO recipient;
    /**
     * Organization the event belongs to; {@code null} if it belongs to none.
     */
    private UUID organizationId;
    /**
     * Values the templates of the type render, e.g. the date of a booking; already formatted for
     * display.
     */
    @NotNull
    private Map<String, String> params = new HashMap<>();
    /**
     * Files sent along with the notification by channels that support them.
     */
    @Valid
    @NotNull
    private List<NotificationAttachmentDTO> attachments = new ArrayList<>();
}
