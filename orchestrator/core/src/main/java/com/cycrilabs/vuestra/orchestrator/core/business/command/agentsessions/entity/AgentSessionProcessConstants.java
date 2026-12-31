package com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.entity;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AgentSessionProcessConstants {
    /**
     * The person that owns the stored session.
     */
    public static final String OWNER_ID = "ownerId";
    /**
     * The references of the session the caller may not read.
     */
    public static final String UNREADABLE_REFERENCES = "unreadableReferences";
}
