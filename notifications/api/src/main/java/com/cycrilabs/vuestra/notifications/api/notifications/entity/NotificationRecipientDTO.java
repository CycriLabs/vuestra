package com.cycrilabs.vuestra.notifications.api.notifications.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Person a notification is sent to. The caller resolves the contact data, so the notifications
 * domain does not depend on the persons domain.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRecipientDTO {
    @NotNull
    private UUID personId;
    /**
     * Email of the person; {@code null} if the person has none, which skips channels that need it.
     */
    @Size(max = 255)
    private String email;
    /**
     * Name to address the person with, e.g. the first and last name.
     */
    @Size(max = 255)
    private String name;
}
