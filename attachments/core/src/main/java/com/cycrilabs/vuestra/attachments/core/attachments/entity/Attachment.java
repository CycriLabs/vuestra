package com.cycrilabs.vuestra.attachments.core.attachments.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.BatchSize;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.DocumentType;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
public class Attachment extends BaseEntity {
    @NotNull
    private String displayName;
    @NotNull
    private String originalName;
    @NotNull
    private String fileType;
    @NotNull
    private long size;
    @NotNull
    private String businessModule;
    private String businessType;
    private String businessIdentifier;
    @NotNull
    @Enumerated(EnumType.STRING)
    private AttachmentStatus status;
    private String description;
    @Enumerated(EnumType.STRING)
    private DocumentType documentType;
    private String contentHash;
    private UUID folderId;
    /**
     * Number of the current version of the content.
     */
    private int version = 1;
    /**
     * User who uploaded the current content.
     */
    private String contentCreator;
    /**
     * Time the current content was uploaded.
     */
    private LocalDateTime contentCreated;

    @BatchSize(size = 100)
    @ElementCollection
    @CollectionTable(name = "attachment_tags", joinColumns = @JoinColumn(name = "attachment_id"))
    @Column(name = "tag", nullable = false, length = 64)
    @OrderBy
    private Set<String> tags = new LinkedHashSet<>();

    @OneToMany(mappedBy = "attachment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AttachmentEntityLink> entityLinks = new ArrayList<>();
}
