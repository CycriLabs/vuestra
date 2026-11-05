-- Preferences of persons to opt out of notification types per channel.

-- com.cycrilabs.vuestra.notifications.core.preferences.entity.NotificationPreference
CREATE TABLE notification_preferences
(
    -- BaseEntity
    id        UUID         NOT NULL,
    creator   VARCHAR(255),
    created   TIMESTAMP(6),
    updated   TIMESTAMP(6),
    -- NotificationPreference
    person_id UUID         NOT NULL,
    type      VARCHAR(255) NOT NULL,
    channel   VARCHAR(255) NOT NULL,
    enabled   BOOLEAN      NOT NULL,

    CONSTRAINT pk_notification_preferences PRIMARY KEY (id),
    CONSTRAINT uk_notification_preferences_person_type_channel UNIQUE (person_id, type, channel)
);
