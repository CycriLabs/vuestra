package com.cycrilabs.vuestra.projects.core.kanban.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Represents a swimlane of a Kanban board. The filter string determines which issues are shown in
 * the swimlane, its syntax is described by
 * {@link com.cycrilabs.vuestra.projects.core.kanban.control.SwimlaneFilter}.
 */
@Getter
@Setter
@Entity
public class KanbanBoardSwimlane extends BaseEntity {
    public static final String COLUMN_KANBAN_BOARD_ID = "kanban_board_id";

    @NotBlank
    private String name;
    @NotBlank
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String filterString;
    private Integer position;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_KANBAN_BOARD_ID, foreignKey = @ForeignKey(name = "fk_kanban_board"))
    private KanbanBoard board;
}
