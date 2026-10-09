package com.cycrilabs.vuestra.notes.core.notes.control;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Extracts links to other notes from the HTML content ({@code data-note-link="<id>"}) and the
 * JSON body ({@code "noteLink": "<id>"}) of a note.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NoteLinkExtractor {
    private static final Pattern LINK = Pattern.compile(
            "(?:data-note-link=\\\\?[\"']|\"noteLink\"\\s*:\\s*\")"
                    + "([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}"
                    + "-[0-9a-fA-F]{12})");

    /**
     * Extracts the distinct IDs of all linked notes in order of their first occurrence.
     *
     * @param self the ID of the note itself, which is never contained in the result
     * @param sources the texts to search, {@code null} values are skipped
     * @return the linked note IDs
     */
    public static Set<UUID> extract(final UUID self, final String... sources) {
        final Set<UUID> result = new LinkedHashSet<>();
        for (final String source : sources) {
            if (source == null) {
                continue;
            }
            final Matcher matcher = LINK.matcher(source);
            while (matcher.find()) {
                final UUID target = UUID.fromString(matcher.group(1));
                if (!target.equals(self)) {
                    result.add(target);
                }
            }
        }
        return result;
    }
}
