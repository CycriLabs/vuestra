package com.cycrilabs.vuestra.attachments.core.folders.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.NamedQuery;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Folder of attachments. Folders can be nested.
 */
@Getter
@Setter
@Entity
@NamedQuery(name = DocumentFolder.FIND_ALL, query = """
        SELECT f FROM DocumentFolder f ORDER BY LOWER(f.name), f.id""")
@NamedQuery(name = DocumentFolder.MOVE_CHILDREN, query = """
        UPDATE DocumentFolder f SET f.parentId = :newParentId WHERE f.parentId = :parentId""")
public class DocumentFolder extends BaseEntity {
    public static final String FIND_ALL = "DocumentFolder.findAll";
    public static final String MOVE_CHILDREN = "DocumentFolder.moveChildren";

    @NotNull
    private String name;
    private UUID parentId;
}
