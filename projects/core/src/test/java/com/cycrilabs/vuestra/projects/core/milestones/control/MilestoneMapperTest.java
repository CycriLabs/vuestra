package com.cycrilabs.vuestra.projects.core.milestones.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.milestones.entity.UpdateMilestoneDTO;
import com.cycrilabs.vuestra.projects.core.milestones.entity.Milestone;

class MilestoneMapperTest {
    private final MilestoneMapper mapper = new MilestoneMapperImpl();

    private Milestone patched(final boolean before, final Boolean closed) {
        final Milestone milestone = new Milestone();
        milestone.setDescription("Old");
        milestone.setClosed(before);
        final UpdateMilestoneDTO payload = new UpdateMilestoneDTO();
        payload.setDescription("New");
        payload.setClosed(closed);
        mapper.patchDTO(payload, milestone);
        return milestone;
    }

    @Test
    void keepsTheClosedFlagIfItIsLeftOut() {
        assertThat(patched(true, null).isClosed()).isTrue();
        assertThat(patched(false, null).isClosed()).isFalse();
        assertThat(patched(true, null).getDescription()).isEqualTo("New");
    }

    @Test
    void closesAndOpensTheMilestone() {
        assertThat(patched(false, true).isClosed()).isTrue();
        assertThat(patched(true, false).isClosed()).isFalse();
    }
}
