package com.cycrilabs.vuestra.mcp.core.infrastructure;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;

import io.quarkiverse.mcp.server.ToolCallException;

/**
 * Resolves the names a model passes to tools (workflow states, milestones, persons, ...) to the
 * matching entity, so tools never need technical IDs.
 */
public final class Names {
    private static final int MAX_LISTED = 30;

    private Names() {
    }

    /**
     * Finds the candidate whose name equals the given name, case ignored, or else the only one
     * whose name contains it.
     *
     * @param kind what is resolved, for the error message, e.g. "status"
     * @param name the name given by the model
     * @param candidates the entities to choose from
     * @param nameOf the name of an entity
     * @param <T> the type of the entities
     * @return the matching entity
     * @throws ToolCallException if no or more than one entity matches; the message lists the
     *         valid names
     */
    public static <T> T resolve(final String kind, final String name,
            final Collection<T> candidates, final Function<T, String> nameOf) {
        final String wanted = normalize(name);
        final List<T> exact = candidates.stream()
                .filter(candidate -> normalize(nameOf.apply(candidate)).equals(wanted))
                .toList();
        if (exact.size() == 1) {
            return exact.getFirst();
        }
        final List<T> matches = exact.isEmpty()
                                ? candidates.stream()
                                        .filter(candidate -> normalize(nameOf.apply(candidate))
                                                .contains(wanted))
                                        .toList()
                                : exact;
        if (matches.size() == 1) {
            return matches.getFirst();
        }
        if (matches.isEmpty()) {
            throw new ToolCallException(String.format("Unknown %s '%s'. Valid values: %s", kind,
                    name, list(candidates, nameOf)));
        }
        throw new ToolCallException(String.format("The %s '%s' is ambiguous. Matching values: %s",
                kind, name, list(matches, nameOf)));
    }

    private static <T> String list(final Collection<T> candidates,
            final Function<T, String> nameOf) {
        if (candidates.isEmpty()) {
            return "none";
        }
        final String listed = candidates.stream()
                .map(nameOf)
                .limit(MAX_LISTED)
                .collect(Collectors.joining(", "));
        return candidates.size() > MAX_LISTED ? listed + ", ..." : listed;
    }

    private static String normalize(final String name) {
        return name == null ? "" : name.strip().toLowerCase(Locale.ROOT);
    }
}
