package com.cycrilabs.vuestra.notes.core.notes.control;

import java.time.Duration;
import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Decides when an automatic version of a note is taken. Automatic versions are throttled so that
 * frequent saves (e.g. auto-save of the editor) do not create a version each time.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AutoVersionPolicy {
    public static final Duration MIN_INTERVAL = Duration.ofMinutes(15);
    /**
     * Maximum number of automatic versions kept per note. Manual versions are never pruned.
     */
    public static final int MAX_AUTO_VERSIONS = 50;

    /**
     * Decides whether the previous state of a note is to be snapshot before an update.
     *
     * @param changed whether name, content or body actually change with the update
     * @param latestVersion creation time of the latest version of the note, {@code null} if none
     * @param now the current time
     * @return true if an automatic version is to be created
     */
    public static boolean shouldSnapshot(final boolean changed, final LocalDateTime latestVersion,
            final LocalDateTime now) {
        if (!changed) {
            return false;
        }
        return latestVersion == null || latestVersion.isBefore(now.minus(MIN_INTERVAL));
    }
}
