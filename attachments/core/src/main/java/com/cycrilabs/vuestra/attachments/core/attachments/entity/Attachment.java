package com.cycrilabs.vuestra.attachments.core.attachments.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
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

    @OneToMany(mappedBy = "attachment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AttachmentEntityLink> entityLinks = new ArrayList<>();
}
