package com.cycrilabs.vuestra.projects.api.kanban.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * DTO representing a swimlane configuration for a Kanban board.
 * Swimlanes are horizontal sections that group issues based on filter criteria.
 */
@Getter
@Setter
public class KanbanBoardSwimlaneDTO extends BaseDTO {
    /**
     * Unique identifier of the swimlane.
     */
    private UUID id;

    /**
     * Name of the swimlane.
     */
    private String name;

    /**
     * Filter string to determine which issues appear in this swimlane. It consists of terms
     * separated by whitespace, each of the form {@code key:value[,value...]} with the keys
     * {@code assignee}, {@code type} and {@code priority}. An issue matches if it has one of the
     * values of every term, e.g. {@code assignee:jdoe priority:HIGH,URGENT type:BUG}. Keys, types
     * and priorities are case-insensitive, assignees are not, and each key may be used once.
     */
    private String filterString;

    /**
     * Position/order of the swimlane on the board (for display ordering).
     */
    private Integer position;
}
