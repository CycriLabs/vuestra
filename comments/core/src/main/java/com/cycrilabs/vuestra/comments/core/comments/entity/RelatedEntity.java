package com.cycrilabs.vuestra.comments.core.comments.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BusinessRelationEntity;

/**
 * Business entity a comment is related to besides the one it is attached to. For example, a
 * comment on an issue can be related to the project of the issue to query all comments of a
 * project.
 */
@Getter
@Setter
@Entity
public class RelatedEntity extends BusinessRelationEntity {
    public static final String COLUMN_COMMENT_ID = "comment_id";

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = COLUMN_COMMENT_ID, foreignKey = @ForeignKey(name = "fk_comment"))
    private Comment comment;

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RelatedEntity)) {
            return false;
        }
        return getId() != null && getId().equals(((RelatedEntity) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
