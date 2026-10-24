package com.cycrilabs.vuestra.projects.core.sprints.control;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.sprints.entity.InvalidSprintException;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintState;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.sprints.entity.Sprint;

class SprintValidatorTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 10, 26);

    private static Project project(final boolean scrumEnabled) {
        final Project project = new Project();
        project.setTitle("Platform");
        project.setScrumEnabled(scrumEnabled);
        return project;
    }

    private static Sprint sprint(final SprintState state) {
        final Sprint sprint = new Sprint();
        sprint.setName("Sprint 1");
        sprint.setState(state);
        return sprint;
    }

    @Test
    void acceptsSprintsOfScrumProjectsOnly() {
        assertThatCode(() -> SprintValidator.validateScrumEnabled(project(true)))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> SprintValidator.validateScrumEnabled(project(false)))
                .isInstanceOf(InvalidSprintException.class)
                .hasMessageContaining("Platform");
    }

    @Test
    void rejectsBlankNames() {
        assertThatCode(() -> SprintValidator.validateName("Sprint 1")).doesNotThrowAnyException();
        assertThatCode(() -> SprintValidator.validateName(null)).doesNotThrowAnyException();
        assertThatThrownBy(() -> SprintValidator.validateName(" "))
                .isInstanceOf(InvalidSprintException.class);
    }

    @Test
    void rejectsEndDatesBeforeTheStartDate() {
        assertThatCode(() -> SprintValidator.validateDates(MONDAY, MONDAY.plusDays(13)))
                .doesNotThrowAnyException();
        assertThatCode(() -> SprintValidator.validateDates(MONDAY, MONDAY))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> SprintValidator.validateDates(MONDAY, MONDAY.minusDays(1)))
                .isInstanceOf(InvalidSprintException.class)
                .hasMessageContaining("2026-10-25");
    }

    @Test
    void acceptsMissingDates() {
        assertThatCode(() -> SprintValidator.validateDates(null, MONDAY))
                .doesNotThrowAnyException();
        assertThatCode(() -> SprintValidator.validateDates(MONDAY, null))
                .doesNotThrowAnyException();
        assertThatCode(() -> SprintValidator.validateDates(null, null))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsChangesOfCompletedSprints() {
        assertThatCode(() -> SprintValidator.validateNotCompleted(sprint(SprintState.PLANNED)))
                .doesNotThrowAnyException();
        assertThatCode(() -> SprintValidator.validateNotCompleted(sprint(SprintState.ACTIVE)))
                .doesNotThrowAnyException();
        assertThatThrownBy(
                () -> SprintValidator.validateNotCompleted(sprint(SprintState.COMPLETED)))
                .isInstanceOf(InvalidSprintException.class);
    }

    @Test
    void startsPlannedSprintsOnly() {
        assertThatCode(() -> SprintValidator.validateStartable(sprint(SprintState.PLANNED)))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> SprintValidator.validateStartable(sprint(SprintState.ACTIVE)))
                .isInstanceOf(InvalidSprintException.class);
        assertThatThrownBy(
                () -> SprintValidator.validateStartable(sprint(SprintState.COMPLETED)))
                .isInstanceOf(InvalidSprintException.class);
    }

    @Test
    void allowsOneActiveSprintOnly() {
        assertThatCode(() -> SprintValidator.validateNoActiveSprint(Optional.empty()))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> SprintValidator.validateNoActiveSprint(
                Optional.of(sprint(SprintState.ACTIVE))))
                .isInstanceOf(InvalidSprintException.class)
                .hasMessageContaining("Sprint 1");
    }

    @Test
    void completesActiveSprintsOnly() {
        assertThatCode(() -> SprintValidator.validateCompletable(sprint(SprintState.ACTIVE)))
                .doesNotThrowAnyException();
        assertThatThrownBy(
                () -> SprintValidator.validateCompletable(sprint(SprintState.PLANNED)))
                .isInstanceOf(InvalidSprintException.class);
        assertThatThrownBy(
                () -> SprintValidator.validateCompletable(sprint(SprintState.COMPLETED)))
                .isInstanceOf(InvalidSprintException.class);
    }

    @Test
    void movesUnfinishedIssuesIntoOtherPlannedSprintsOnly() {
        final Sprint active = sprint(SprintState.ACTIVE);

        assertThatCode(() -> SprintValidator.validateCompletionTarget(active,
                sprint(SprintState.PLANNED))).doesNotThrowAnyException();
        assertThatThrownBy(() -> SprintValidator.validateCompletionTarget(active, active))
                .isInstanceOf(InvalidSprintException.class);
        assertThatThrownBy(() -> SprintValidator.validateCompletionTarget(active,
                sprint(SprintState.COMPLETED)))
                .isInstanceOf(InvalidSprintException.class);
    }

    @Test
    void deletesPlannedSprintsOnly() {
        assertThatCode(() -> SprintValidator.validateDeletable(sprint(SprintState.PLANNED)))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> SprintValidator.validateDeletable(sprint(SprintState.ACTIVE)))
                .isInstanceOf(InvalidSprintException.class);
        assertThatThrownBy(
                () -> SprintValidator.validateDeletable(sprint(SprintState.COMPLETED)))
                .isInstanceOf(InvalidSprintException.class);
    }
}
