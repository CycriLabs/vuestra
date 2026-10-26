package com.cycrilabs.vuestra.attachments.core.attachments.entity;

import java.sql.Blob;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Previous content of an attachment. When new content is uploaded, the current content is kept
 * as a version; {@code creator} and {@code created} are the uploader and upload time of that
 * content.
 */
@Getter
@Setter
@Entity
public class AttachmentVersion extends BaseEntity {
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attachment_id",
            foreignKey = @ForeignKey(name = "fk_attachment_version_attachment"))
    private Attachment attachment;
    private int version;
    @NotNull
    private String originalName;
    @NotNull
    private String fileType;
    private long size;
    private String contentHash;
    @Lob
    private Blob binaryData;
}
