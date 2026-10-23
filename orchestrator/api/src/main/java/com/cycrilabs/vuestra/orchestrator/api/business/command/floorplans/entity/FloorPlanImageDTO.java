package com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity;

import java.util.UUID;

/**
 * Background image of a floor plan, stored as attachment.
 *
 * @param id
 *         ID of the underlying attachment
 * @param ref
 *         reference to the image within the layout, i.e. the value of {@code Floor.image}
 */
public record FloorPlanImageDTO(UUID id, String ref, String fileName, String mimeType,
                                long size) {
    public static final String REF_PREFIX = "attachment:";
    /**
     * Maximum size of an image in bytes (10 MB).
     */
    public static final long MAX_SIZE = 10L * 1024 * 1024;

    public static String ref(final UUID id) {
        return REF_PREFIX + id;
    }
}
