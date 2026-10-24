package com.cycrilabs.vuestra.projects.core.sprints.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.sprints.entity.CreateSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintState;
import com.cycrilabs.vuestra.projects.api.sprints.entity.UpdateSprintDTO;
import com.cycrilabs.vuestra.projects.core.sprints.entity.Sprint;

class SprintMapperTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 10, 26);

    private final SprintMapper mapper = new SprintMapperImpl();

    private static Sprint sprint() {
        final Sprint sprint = new Sprint();
        sprint.setName("Sprint 1");
        sprint.setGoal("Ship the backlog");
        sprint.setStartDate(MONDAY);
        sprint.setEndDate(MONDAY.plusDays(13));
        return sprint;
    }

    @Test
    void createsPlannedSprints() {
        final CreateSprintDTO payload = new CreateSprintDTO();
        payload.setName("Sprint 1");
        payload.setGoal(" ");
        payload.setStartDate(MONDAY);

        final Sprint sprint = mapper.fromDTO(payload);

        assertThat(sprint.getName()).isEqualTo("Sprint 1");
        assertThat(sprint.getGoal()).isNull();
        assertThat(sprint.getStartDate()).isEqualTo(MONDAY);
        assertThat(sprint.getEndDate()).isNull();
        assertThat(sprint.getState()).isEqualTo(SprintState.PLANNED);
    }

    @Test
    void keepsFieldsThatAreNotUpdated() {
        final Sprint sprint = sprint();

        mapper.patchEntity(new UpdateSprintDTO(), sprint);

        assertThat(sprint.getName()).isEqualTo("Sprint 1");
        assertThat(sprint.getGoal()).isEqualTo("Ship the backlog");
        assertThat(sprint.getStartDate()).isEqualTo(MONDAY);
        assertThat(sprint.getEndDate()).isEqualTo(MONDAY.plusDays(13));
    }

    @Test
    void updatesFieldsAndRemovesBlankGoals() {
        final Sprint sprint = sprint();
        final UpdateSprintDTO payload = new UpdateSprintDTO();
        payload.setName("Sprint 2");
        payload.setGoal("");
        payload.setEndDate(MONDAY.plusDays(6));

        mapper.patchEntity(payload, sprint);

        assertThat(sprint.getName()).isEqualTo("Sprint 2");
        assertThat(sprint.getGoal()).isNull();
        assertThat(sprint.getStartDate()).isEqualTo(MONDAY);
        assertThat(sprint.getEndDate()).isEqualTo(MONDAY.plusDays(6));
    }
}
