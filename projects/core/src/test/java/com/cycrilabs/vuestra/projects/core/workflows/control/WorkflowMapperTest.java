package com.cycrilabs.vuestra.projects.core.workflows.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowStateDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowStateCategory;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;

class WorkflowMapperTest {
    private final WorkflowMapper mapper = new WorkflowMapperImpl();

    private static CreateWorkflowStateDTO statePayload(final WorkflowStateCategory category) {
        final CreateWorkflowStateDTO payload = new CreateWorkflowStateDTO();
        payload.setName("Done");
        payload.setCategory(category);
        return payload;
    }

    private Workflow patched(final boolean before, final Boolean standard) {
        final Workflow workflow = new Workflow();
        workflow.setName("Old");
        workflow.setStandard(before);
        final UpdateWorkflowDTO payload = new UpdateWorkflowDTO();
        payload.setName("New");
        payload.setStandard(standard);
        mapper.patchDTO(payload, workflow);
        return workflow;
    }

    @Test
    void keepsTheStandardFlagIfItIsLeftOut() {
        assertThat(patched(true, null).isStandard()).isTrue();
        assertThat(patched(false, null).isStandard()).isFalse();
        assertThat(patched(true, null).getName()).isEqualTo("New");
    }

    @Test
    void setsAndRemovesTheStandardFlag() {
        assertThat(patched(false, true).isStandard()).isTrue();
        assertThat(patched(true, false).isStandard()).isFalse();
    }

    @Test
    void storesTheCategoryOfNewStatesAndDefaultsToTodo() {
        assertThat(mapper.fromDTO(statePayload(WorkflowStateCategory.DONE)).getCategory())
                .isEqualTo(WorkflowStateCategory.DONE);
        assertThat(mapper.fromDTO(statePayload(null)).getCategory())
                .isEqualTo(WorkflowStateCategory.TODO);
    }

    @Test
    void returnsTheCategoryOfStates() {
        final WorkflowState state = new WorkflowState();
        state.setName("In progress");
        state.setCategory(WorkflowStateCategory.IN_PROGRESS);

        assertThat(mapper.toDTO(state).getCategory()).isEqualTo(WorkflowStateCategory.IN_PROGRESS);
    }

    @Test
    void replacesAllValuesOfExistingStatesButTheId() {
        final UUID id = UUID.randomUUID();
        final WorkflowState state = new WorkflowState();
        state.setId(id);
        state.setName("Done");
        state.setDescription("Old");
        state.setCategory(WorkflowStateCategory.DONE);
        final CreateWorkflowStateDTO payload = statePayload(null);
        payload.setPosition(4);

        mapper.updateEntity(payload, state);

        assertThat(state.getId()).isEqualTo(id);
        assertThat(state.getPosition()).isEqualTo(4);
        assertThat(state.getDescription()).isNull();
        assertThat(state.getCategory()).isEqualTo(WorkflowStateCategory.TODO);
    }

    @Test
    void newStatesAreToDo() {
        assertThat(new WorkflowState().getCategory()).isEqualTo(WorkflowStateCategory.TODO);
    }
}
