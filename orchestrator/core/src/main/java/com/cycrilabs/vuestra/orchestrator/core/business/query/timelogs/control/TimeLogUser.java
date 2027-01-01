package com.cycrilabs.vuestra.orchestrator.core.business.query.timelogs.control;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

/**
 * Determines whose time logs are the own ones of the current user.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TimeLogUser {
    /**
     * Get the ID new time logs of the current user are stored with: the person ID, or the
     * preferred username if there is no person (see the process creator variable).
     *
     * @return the user ID, or {@code null} without an authenticated user
     */
    public static String getId(final AuthenticatedUser user) {
        return user.getPersonId() != null ? user.getPersonId() : user.getPreferredUsername();
    }
}
