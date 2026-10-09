package com.cycrilabs.vuestra.notes.core.notes.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteStatus;

@Getter
@Setter
@Entity
@Table(name = "notes")
@NamedQuery(name = Note.FIND_ALL,
        query = "SELECT n FROM Note n WHERE n.status <> :" + Note.PARAM_EXCLUDED_STATUS
                + " ORDER BY n.orderIndex, n.id")
@NamedQuery(name = Note.COUNT_ALL,
        query = "SELECT COUNT(n) FROM Note n WHERE n.status <> :" + Note.PARAM_EXCLUDED_STATUS)
public class Note extends BaseEntity {
    public static final String FIND_ALL = "Note.findAll";
    public static final String COUNT_ALL = "Note.countAll";
    public static final String PARAM_EXCLUDED_STATUS = "excludedStatus";

    @NotNull
    private String name;
    private int orderIndex;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String content;
    @NotNull
    @Enumerated(EnumType.STRING)
    private NoteStatus status;
    private String businessModule;
    private String businessType;
    private String businessIdentifier;
    private UUID notebookId;
}
