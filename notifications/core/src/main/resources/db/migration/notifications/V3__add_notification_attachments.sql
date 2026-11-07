-- Files sent along with a notification, e.g. calendar events
-- (com.cycrilabs.vuestra.notifications.core.notifications.entity.Notification): a JSON array of
-- objects with 'filename', 'contentType' and 'content'.
ALTER TABLE notifications
    ADD COLUMN attachments JSONB NOT NULL DEFAULT '[]';
