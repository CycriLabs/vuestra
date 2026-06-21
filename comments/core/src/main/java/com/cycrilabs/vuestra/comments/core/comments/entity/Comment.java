package com.cycrilabs.vuestra.comments.core.comments.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.NamedQuery;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.comments.api.comments.entity.Constants;
import com.cycrilabs.vuestra.comments.api.comments.entity.Status;
import com.cycrilabs.vuestra.jpa.ext.entity.BusinessRelationEntity;

@Getter
@Setter
@Entity
@NamedQuery(name = Comment.FIND_BY_ID,
        query = "SELECT c FROM Comment c WHERE c.id = :" + Comment.COLUMN_ID)
public class Comment extends BusinessRelationEntity {
    public static final String FIND_BY_ID = "Comment.findById";

    public static final String COLUMN_ID = "id";

    @NotBlank
    @Column(length = Constants.MAX_CONTENT_LENGTH)
    private String content;
    @NotNull
    private Status status;
    private boolean deleted;

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Comment)) {
            return false;
        }
        return getId() != null && getId().equals(((Comment) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
