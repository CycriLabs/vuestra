package com.cycrilabs.vuestra.projects.core.kanban.control;

import java.text.MessageFormat;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuePriority;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueType;
import com.cycrilabs.vuestra.projects.api.kanban.entity.InvalidKanbanBoardException;

/**
 * The parsed filter string of a Kanban board swimlane or of a Kanban board, whose filter limits
 * the issues shown on the board before they are put into swimlanes. The filter string consists of
 * terms separated by whitespace, each term has the form {@code key:value[,value...]}, e.g.
 * {@code assignee:jdoe priority:HIGH,URGENT type:BUG}. The supported keys are:
 * <ul>
 *     <li>{@code assignee}: the assignee of the issue, compared case-sensitively,</li>
 *     <li>{@code type}: the {@link IssueType} of the issue,</li>
 *     <li>{@code priority}: the {@link IssuePriority} of the issue.</li>
 * </ul>
 * Keys, types and priorities are case-insensitive. An issue matches the filter if it matches all
 * terms; it matches a term if it has one of the term's values. Each key may be used once.
 *
 * @param assignees  the accepted assignees, empty to accept any assignee
 * @param types      the accepted issue types, empty to accept any type
 * @param priorities the accepted priorities, empty to accept any priority
 */
public record SwimlaneFilter(Set<String> assignees, Set<IssueType> types,
                             Set<IssuePriority> priorities) {
    /**
     * The filter matching all issues, e.g. of a board without filter string.
     */
    public static final SwimlaneFilter ALL = new SwimlaneFilter(Set.of(), Set.of(), Set.of());
    private static final String KEY_ASSIGNEE = "assignee";
    private static final String KEY_TYPE = "type";
    private static final String KEY_PRIORITY = "priority";

    /**
     * Parses the given filter string.
     *
     * @param filterString the filter string of a swimlane or board
     * @return the parsed filter
     * @throws InvalidKanbanBoardException if the filter string is blank or does not follow the
     *                                     syntax
     */
    public static SwimlaneFilter parse(final String filterString) {
        if (filterString == null || filterString.isBlank()) {
            throw new InvalidKanbanBoardException("The filter string must not be blank.");
        }
        Set<String> assignees = Set.of();
        Set<IssueType> types = Set.of();
        Set<IssuePriority> priorities = Set.of();
        final Set<String> seenKeys = new HashSet<>();
        for (final String term : filterString.strip().split("\\s+")) {
            final int separator = term.indexOf(':');
            if (separator <= 0) {
                throw invalid(filterString, MessageFormat.format(
                        "term \"{0}\" is not of the form key:value", term));
            }
            final String key = term.substring(0, separator).toLowerCase(Locale.ROOT);
            if (!seenKeys.add(key)) {
                throw invalid(filterString, MessageFormat.format("key \"{0}\" is used twice", key));
            }
            final Set<String> values = splitValues(filterString, term,
                    term.substring(separator + 1));
            switch (key) {
                case KEY_ASSIGNEE -> assignees = values;
                case KEY_TYPE -> types = toEnums(filterString, key, values, IssueType::valueOf);
                case KEY_PRIORITY ->
                        priorities = toEnums(filterString, key, values, IssuePriority::valueOf);
                default -> throw invalid(filterString, MessageFormat.format(
                        "unknown key \"{0}\", supported keys are {1}, {2} and {3}", key,
                        KEY_ASSIGNEE, KEY_TYPE, KEY_PRIORITY));
            }
        }
        return new SwimlaneFilter(assignees, types, priorities);
    }

    /**
     * Checks whether the given issue matches the filter.
     *
     * @param issue the issue to check
     * @return {@code true} if the issue matches all terms of the filter
     */
    public boolean matches(final IssueDTO issue) {
        return (assignees.isEmpty() || assignees.contains(issue.getAssignee()))
                && (types.isEmpty() || types.contains(issue.getType()))
                && (priorities.isEmpty() || priorities.contains(issue.getPriority()));
    }

    private static Set<String> splitValues(final String filterString, final String term,
            final String values) {
        final String[] parts = values.split(",", -1);
        if (Arrays.stream(parts).anyMatch(String::isEmpty)) {
            throw invalid(filterString, MessageFormat.format(
                    "term \"{0}\" has an empty value", term));
        }
        return new LinkedHashSet<>(Arrays.asList(parts));
    }

    private static <E extends Enum<E>> Set<E> toEnums(final String filterString,
            final String key, final Set<String> values, final Function<String, E> valueOf) {
        final Set<E> enums = new LinkedHashSet<>();
        for (final String value : values) {
            try {
                enums.add(valueOf.apply(value.toUpperCase(Locale.ROOT)));
            } catch (final IllegalArgumentException e) {
                throw invalid(filterString, MessageFormat.format(
                        "\"{0}\" is not a valid {1}", value, key));
            }
        }
        return enums;
    }

    private static InvalidKanbanBoardException invalid(final String filterString,
            final String reason) {
        return new InvalidKanbanBoardException(MessageFormat.format(
                "Invalid filter \"{0}\": {1}.", filterString, reason));
    }
}
