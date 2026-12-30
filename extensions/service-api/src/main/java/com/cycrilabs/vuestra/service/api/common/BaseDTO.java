package com.cycrilabs.vuestra.service.api.common;

import java.time.Instant;

import lombok.Getter;
import lombok.Setter;

/**
 * Base DTO for all DTOs that should share a common set of fields like creator, created, updated.
 */
@Getter
@Setter
public class BaseDTO {
    /**
     * The creator of the entity.
     */
    private String creator;
    /**
     * The date and time when the entity was created.
     */
    private Instant created;
    /**
     * The date and time when the entity was last updated.
     */
    private Instant updated;
}
