package com.cycrilabs.vuestra.nexus.api.permissions;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Permissions of the ai-nexus module, granted through roles and checked with
 * {@code @RolesAllowed}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AiNexusPermissions {
    public static final String MODULE = "ai-nexus";

    public static final String CHAT_CREATE = "ai-nexus.chat.create";
    public static final String RECEIPTS_PARSE = "ai-nexus.receipts.parse";
}
