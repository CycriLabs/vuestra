package com.cycrilabs.vuestra.notes.core.notebooks.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Notebook grouping notes. Notebooks are private to their creator and can be nested.
 */
@Getter
@Setter
@Entity
@Table(name = "notebooks")
@NamedQuery(name = Notebook.FIND_ALL, query = """
        SELECT n FROM Notebook n
        WHERE :user IS NULL OR n.creator IS NULL OR n.creator = :user
        ORDER BY n.orderIndex, n.name, n.id""")
@NamedQuery(name = Notebook.MOVE_CHILDREN, query = """
        UPDATE Notebook n SET n.parentId = :newParentId WHERE n.parentId = :parentId""")
public class Notebook extends BaseEntity {
    public static final String FIND_ALL = "Notebook.findAll";
    public static final String MOVE_CHILDREN = "Notebook.moveChildren";

    @NotNull
    private String name;
    private String color;
    private String icon;
    private UUID parentId;
    private int orderIndex;
}
