package com.cycrilabs.vuestra.attachments.api.attachments.entity;

public enum AttachmentStatus {
    /**
     * Attachments in draft state are not visible to the public. They are still being worked on.
     * They may be candidates for frequent hard deletes.
     */
    DRAFT,
    PUBLISHED,
    ARCHIVED,
    /**
     * Attachments in deleted state are not visible to the public. They reflect a soft deletion
     * of an attachment. They may be candidates for frequent hard deletes, but may also be available
     * for recovery.
     */
    DELETED,
    RECOVERED
}
