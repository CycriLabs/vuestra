package com.cycrilabs.vuestra.attachments.api.attachments.entity;

import java.util.UUID;

/**
 * Exception thrown when an invalid status transition is attempted.
 */
public class InvalidStatusTransition extends Exception {
    public InvalidStatusTransition(final UUID id, final AttachmentStatus current,
            final AttachmentStatus next) {
        super("Invalid status transition for attachment " + id + ": " + current + " -> " + next);
    }
}
