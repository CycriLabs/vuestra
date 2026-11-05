-- Tables for the notifications domain: the outbox and log of notifications.
-- The schema is created and set as default by Flyway
-- (quarkus.flyway.notifications.schemas=notifications).

-- com.cycrilabs.vuestra.notifications.core.notifications.entity.Notification
CREATE TABLE notifications
(
    -- BaseEntity
    id                  UUID                        NOT NULL,
    creator             VARCHAR(255),
    created             TIMESTAMP(6),
    updated             TIMESTAMP(6),
    -- Notification
    type                VARCHAR(255)                NOT NULL,
    channel             VARCHAR(255)                NOT NULL,
    recipient_person_id UUID                        NOT NULL,
    recipient_email     VARCHAR(255),
    recipient_name      VARCHAR(255),
    organization_id     UUID,
    params              JSONB                       NOT NULL,
    status              VARCHAR(255)                NOT NULL,
    attempts            INTEGER                     NOT NULL,
    next_attempt_at     TIMESTAMP(6) WITH TIME ZONE,
    last_error          TEXT,
    sent_at             TIMESTAMP(6) WITH TIME ZONE,

    CONSTRAINT pk_notifications PRIMARY KEY (id)
);

-- Only pending notifications are read by the dispatcher.
CREATE INDEX idx_notifications_pending
    ON notifications (next_attempt_at)
    WHERE status = 'PENDING';

CREATE INDEX idx_notifications_recipient
    ON notifications (recipient_person_id);
