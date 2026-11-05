package com.cycrilabs.vuestra.notifications.core.preferences.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;

/**
 * Whether a person receives notifications of a type through a channel; without a preference, the
 * person receives them.
 */
@Getter
@Setter
@Entity
@Table(name = "notification_preferences", uniqueConstraints = @UniqueConstraint(
        name = "uk_notification_preferences_person_type_channel",
        columnNames = { "person_id", "type", "channel" }))
@NamedQuery(name = NotificationPreference.FIND_BY_PERSON, query = """
        SELECT p FROM NotificationPreference p WHERE p.personId = :personId""")
@NamedQuery(name = NotificationPreference.FIND_DISABLED_CHANNELS, query = """
        SELECT p.channel FROM NotificationPreference p
        WHERE p.personId = :personId AND p.type = :type AND p.enabled = false""")
public class NotificationPreference extends BaseEntity {
    public static final String FIND_BY_PERSON = "NotificationPreference.findByPerson";
    public static final String FIND_DISABLED_CHANNELS =
            "NotificationPreference.findDisabledChannels";

    @NotNull
    private UUID personId;
    @NotNull
    @Enumerated(EnumType.STRING)
    private NotificationType type;
    @NotNull
    private String channel;
    private boolean enabled;
}
