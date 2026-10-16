package com.cycrilabs.vuestra.projects.core.kanban.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard;

class KanbanBoardMapperTest {
    private final KanbanBoardMapper mapper = new KanbanBoardMapperImpl();

    private static CreateKanbanBoardDTO createPayload(final String filterString) {
        final CreateKanbanBoardDTO payload = new CreateKanbanBoardDTO();
        payload.setName("Board");
        payload.setFilterString(filterString);
        return payload;
    }

    private static KanbanBoard board(final String filterString) {
        final KanbanBoard board = new KanbanBoard();
        board.setName("Board");
        board.setFilterString(filterString);
        return board;
    }

    private static UpdateKanbanBoardDTO updatePayload(final String filterString) {
        final UpdateKanbanBoardDTO payload = new UpdateKanbanBoardDTO();
        payload.setFilterString(filterString);
        return payload;
    }

    @Test
    void storesTheFilterStringOfNewBoardsAndBlankOnesAsNull() {
        assertThat(mapper.fromDTO(createPayload("type:BUG")).getFilterString())
                .isEqualTo("type:BUG");
        assertThat(mapper.fromDTO(createPayload(" ")).getFilterString()).isNull();
        assertThat(mapper.fromDTO(createPayload(null)).getFilterString()).isNull();
    }

    @Test
    void keepsReplacesOrRemovesTheFilterStringOfUpdatedBoards() {
        final KanbanBoard kept = board("type:BUG");
        mapper.patchEntity(updatePayload(null), kept);
        assertThat(kept.getFilterString()).isEqualTo("type:BUG");

        final KanbanBoard replaced = board("type:BUG");
        mapper.patchEntity(updatePayload("assignee:jdoe"), replaced);
        assertThat(replaced.getFilterString()).isEqualTo("assignee:jdoe");

        final KanbanBoard removed = board("type:BUG");
        mapper.patchEntity(updatePayload(""), removed);
        assertThat(removed.getFilterString()).isNull();
    }

    @Test
    void returnsTheFilterStringOfBoards() {
        assertThat(mapper.toDTO(board("priority:HIGH")).getFilterString())
                .isEqualTo("priority:HIGH");
    }
}
