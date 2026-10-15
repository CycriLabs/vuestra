package com.cycrilabs.vuestra.projects.core.kanban.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuePriority;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueType;
import com.cycrilabs.vuestra.projects.api.kanban.entity.InvalidKanbanBoardException;

class SwimlaneFilterTest {
    private static IssueDTO issue(final String assignee, final IssueType type,
            final IssuePriority priority) {
        final IssueDTO issue = new IssueDTO();
        issue.setAssignee(assignee);
        issue.setType(type);
        issue.setPriority(priority);
        return issue;
    }

    @Test
    void parsesAllKeys() {
        final SwimlaneFilter filter =
                SwimlaneFilter.parse("assignee:jdoe priority:HIGH,URGENT type:BUG");

        assertThat(filter.assignees()).containsExactly("jdoe");
        assertThat(filter.priorities()).containsExactly(IssuePriority.HIGH, IssuePriority.URGENT);
        assertThat(filter.types()).containsExactly(IssueType.BUG);
    }

    @Test
    void parsesKeysAndEnumValuesCaseInsensitivelyButKeepsAssignees() {
        final SwimlaneFilter filter =
                SwimlaneFilter.parse("  Assignee:JDoe,amy\tTYPE:bug,Feature  ");

        assertThat(filter.assignees()).containsExactly("JDoe", "amy");
        assertThat(filter.types()).containsExactly(IssueType.BUG, IssueType.FEATURE);
        assertThat(filter.priorities()).isEmpty();
    }

    @Test
    void matchesIssuesHavingOneValueOfEveryTerm() {
        final SwimlaneFilter filter = SwimlaneFilter.parse("assignee:jdoe priority:HIGH,URGENT");

        assertThat(filter.matches(issue("jdoe", IssueType.BUG, IssuePriority.HIGH))).isTrue();
        assertThat(filter.matches(issue("jdoe", IssueType.STORY, IssuePriority.URGENT))).isTrue();
        assertThat(filter.matches(issue("jdoe", IssueType.BUG, IssuePriority.LOW))).isFalse();
        assertThat(filter.matches(issue("amy", IssueType.BUG, IssuePriority.HIGH))).isFalse();
        assertThat(filter.matches(issue(null, IssueType.BUG, IssuePriority.HIGH))).isFalse();
        assertThat(filter.matches(issue("JDOE", IssueType.BUG, IssuePriority.HIGH))).isFalse();
    }

    @Test
    void acceptsAnyValueOfKeysNotUsed() {
        final SwimlaneFilter filter = SwimlaneFilter.parse("type:EPIC");

        assertThat(filter.matches(issue(null, IssueType.EPIC, IssuePriority.LOW))).isTrue();
        assertThat(filter.matches(issue("jdoe", IssueType.EPIC, IssuePriority.URGENT))).isTrue();
        assertThat(filter).isEqualTo(new SwimlaneFilter(Set.of(), Set.of(IssueType.EPIC),
                Set.of()));
    }

    @Test
    void rejectsBlankFilters() {
        assertThatThrownBy(() -> SwimlaneFilter.parse(null))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("must not be blank");
        assertThatThrownBy(() -> SwimlaneFilter.parse(" \t "))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("must not be blank");
    }

    @Test
    void rejectsTermsWithoutKey() {
        assertThatThrownBy(() -> SwimlaneFilter.parse("jdoe"))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("\"jdoe\" is not of the form key:value");
        assertThatThrownBy(() -> SwimlaneFilter.parse(":BUG"))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("is not of the form key:value");
    }

    @Test
    void rejectsEmptyValues() {
        assertThatThrownBy(() -> SwimlaneFilter.parse("assignee:"))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("has an empty value");
        assertThatThrownBy(() -> SwimlaneFilter.parse("type:BUG,"))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("has an empty value");
        assertThatThrownBy(() -> SwimlaneFilter.parse("priority:HIGH,,LOW"))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("has an empty value");
    }

    @Test
    void rejectsUnknownKeys() {
        assertThatThrownBy(() -> SwimlaneFilter.parse("type:BUG milestone:v1"))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("unknown key \"milestone\"")
                .hasMessageContaining("Invalid swimlane filter \"type:BUG milestone:v1\"");
    }

    @Test
    void rejectsUnknownTypesAndPriorities() {
        assertThatThrownBy(() -> SwimlaneFilter.parse("type:TASK"))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("\"TASK\" is not a valid type");
        assertThatThrownBy(() -> SwimlaneFilter.parse("priority:HIGH,CRITICAL"))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("\"CRITICAL\" is not a valid priority");
    }

    @Test
    void rejectsKeysUsedTwice() {
        assertThatThrownBy(() -> SwimlaneFilter.parse("type:BUG Type:FEATURE"))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("key \"type\" is used twice");
    }
}
