package com.cycrilabs.vuestra.projects.api.kanban.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for creating a swimlane on a Kanban board.
 */
@Getter
@Setter
public class CreateKanbanBoardSwimlaneDTO {
    /**
     * Name of the swimlane.
     */
    @NotBlank
    private String name;

    /**
     * Filter string to determine which issues appear in this swimlane. It consists of terms
     * separated by whitespace, each of the form {@code key:value[,value...]} with the keys
     * {@code assignee}, {@code type} and {@code priority}. An issue matches if it has one of the
     * values of every term, e.g. {@code assignee:jdoe priority:HIGH,URGENT type:BUG}. Keys, types
     * and priorities are case-insensitive, assignees are not, and each key may be used once.
     */
    @NotBlank
    private String filterString;

    /**
     * Position/order of the swimlane on the board (for display ordering).
     */
    private Integer position;
}
