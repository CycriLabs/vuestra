package com.cycrilabs.vuestra.agentsessions.core.sessions.entity;

/**
 * Who decided about a link. What a user did by hand counts more than any upload, so it does not
 * matter whether a tool sends such a link too.
 */
public enum AgentSessionLinkOrigin {
    /**
     * Only uploads have set the link; it goes when an upload no longer contains it.
     */
    UPLOAD,
    /**
     * A user has added the link; uploads do not change it.
     */
    MANUAL,
    /**
     * A user has removed the link. The row only stays so that uploads do not bring the link back;
     * it is never shown.
     */
    REMOVED;

    public boolean isVisible() {
        return this != REMOVED;
    }
}
