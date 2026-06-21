package com.cycrilabs.vuestra.attachments.core.attachments.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
public class AttachmentEntityLink extends BaseEntity {
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attachment_id",
            foreignKey = @ForeignKey(name = "fk_attachment_entity_link_attachment"))
    private Attachment attachment;

    @NotNull
    private String businessModule;

    @NotNull
    private String businessType;

    @NotNull
    private String businessIdentifier;
}
