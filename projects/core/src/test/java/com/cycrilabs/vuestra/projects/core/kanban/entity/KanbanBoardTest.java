package com.cycrilabs.vuestra.projects.core.kanban.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;

class KanbanBoardTest {
    private static Workflow workflow(final String... stateNames) {
        final Workflow workflow = new Workflow();
        for (final String name : stateNames) {
            final WorkflowState state = new WorkflowState();
            state.setId(UUID.randomUUID());
            state.setName(name);
            workflow.addState(state);
        }
        return workflow;
    }

    private static KanbanBoardColumnSetting columnSetting(final WorkflowState state,
            final Integer wipLimit) {
        final KanbanBoardColumnSetting columnSetting = new KanbanBoardColumnSetting();
        columnSetting.setState(state);
        columnSetting.setWipLimit(wipLimit);
        return columnSetting;
    }

    @Test
    void migratesVisibleStatesAndColumnSettingsByStateName() {
        final Workflow workflow = workflow("Open", "In Progress", "Done");
        final KanbanBoard board = new KanbanBoard();
        board.replaceVisibleStates(List.of(workflow.findStateByName("In Progress"),
                workflow.findStateByName("Done")));
        board.replaceColumnSettings(List.of(
                columnSetting(workflow.findStateByName("In Progress"), 3),
                columnSetting(workflow.findStateByName("Done"), null)));
        final Workflow otherWorkflow = workflow("Open", "In Progress", "Closed");

        board.migrateStates(otherWorkflow);

        assertThat(board.getVisibleStates())
                .containsExactly(otherWorkflow.findStateByName("In Progress"));
        assertThat(board.getColumnSettings()).singleElement()
                .satisfies(columnSetting -> {
                    assertThat(columnSetting.getState())
                            .isSameAs(otherWorkflow.findStateByName("In Progress"));
                    assertThat(columnSetting.getWipLimit()).isEqualTo(3);
                });
    }

    @Test
    void dropsStatesRemovedFromTheWorkflow() {
        final Workflow workflow = workflow("Open", "Done");
        final WorkflowState open = workflow.findStateByName("Open");
        final WorkflowState done = workflow.findStateByName("Done");
        final KanbanBoard board = new KanbanBoard();
        board.replaceVisibleStates(List.of(open, done));
        board.replaceColumnSettings(List.of(columnSetting(open, 5), columnSetting(done, 2)));

        workflow.getStates().remove(done);
        board.migrateStates(workflow);

        assertThat(board.getVisibleStates()).containsExactly(open);
        assertThat(board.getColumnSettings()).singleElement()
                .satisfies(setting -> {
                    assertThat(setting.getState()).isSameAs(open);
                    assertThat(setting.getWipLimit()).isEqualTo(5);
                });
    }
}
