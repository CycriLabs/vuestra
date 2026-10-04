package com.cycrilabs.vuestra.accounting.core.tags.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = Taggable.TABLE_NAME, uniqueConstraints = {
        @UniqueConstraint(name = "uk_taggable_id_type",
                columnNames = { Taggable.COLUMN_TAG_ID, Taggable_.TAGGABLE_ID, Taggable_.TYPE })
})
@NamedQuery(name = Taggable.FIND_BY_TYPE_AND_TAGGABLE_IDS, query = """
        SELECT t FROM Taggable t JOIN FETCH t.tag
        WHERE t.type = :type AND t.taggableId IN :ids""")
@NamedQuery(name = Taggable.DELETE_BY_TAGGABLE, query = """
        DELETE FROM Taggable t WHERE t.type = :type AND t.taggableId = :taggableId""")
@NamedQuery(name = Taggable.DELETE_BY_TAGGABLE_AND_TAG, query = """
        DELETE FROM Taggable t
        WHERE t.type = :type AND t.taggableId = :taggableId AND t.tag.id = :tagId""")
public class Taggable extends BaseEntity {
    public static final String FIND_BY_TYPE_AND_TAGGABLE_IDS = "Taggable.findByTypeAndTaggableIds";
    public static final String DELETE_BY_TAGGABLE = "Taggable.deleteByTaggable";
    public static final String DELETE_BY_TAGGABLE_AND_TAG = "Taggable.deleteByTaggableAndTag";
    public static final String TABLE_NAME = "taggables";
    public static final String COLUMN_TAG_ID = "tag_id";

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_TAG_ID, foreignKey = @ForeignKey(name = "fk_tag"))
    private Tag tag;
    @NotNull
    private UUID taggableId;
    @NotNull
    private String type;
}
