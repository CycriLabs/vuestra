package com.cycrilabs.vuestra.notifications.core.notifications.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationAttachmentDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;

/**
 * Notification of a person through one channel. The table is the outbox the notifications are
 * sent from and the log of the sent ones.
 */
@Getter
@Setter
@Entity
@Table(name = "notifications")
public class Notification extends BaseEntity {
    @NotNull
    @Enumerated(EnumType.STRING)
    private NotificationType type;
    /**
     * Id of the channel that sends the notification.
     *
     * @see com.cycrilabs.vuestra.notifications.core.channels.control.NotificationChannel#id()
     */
    @NotNull
    private String channel;
    @NotNull
    private UUID recipientPersonId;
    private String recipientEmail;
    private String recipientName;
    private UUID organizationId;
    @NotNull
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, String> params = new HashMap<>();
    @NotNull
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<NotificationAttachmentDTO> attachments = new ArrayList<>();
    @NotNull
    @Enumerated(EnumType.STRING)
    private NotificationStatus status = NotificationStatus.PENDING;
    /**
     * Number of attempts to send the notification so far.
     */
    private int attempts;
    /**
     * Earliest time of the next attempt; {@code null} once sent or failed.
     */
    private Instant nextAttemptAt;
    /**
     * Reason the last attempt failed; {@code null} if it succeeded or there was none.
     */
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String lastError;
    private Instant sentAt;
}
