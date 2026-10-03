package com.cycrilabs.vuestra.orchestrator.core.business.command.shared.entity;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SharedProcessConstants {
    /**
     * Constant to access the business process variable that stores the internal ID of an entity.
     * Typically, this is a generated value like a UUID or counter.
     */
    public static final String SYSTEM_IDENTIFIER = "systemIdentifier";

    /**
     * Constant to access the business process variable that stores the business type of entity.
     */
    public static final String BUSINESS_TYPE = "businessType";
    /**
     * Constant to access the business process variable that stores the business identifier of an
     * entity. This is typically a human-readable value.
     */
    public static final String BUSINESS_IDENTIFIER = "businessIdentifier";
}
