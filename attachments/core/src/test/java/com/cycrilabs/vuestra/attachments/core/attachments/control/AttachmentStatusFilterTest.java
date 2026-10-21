package com.cycrilabs.vuestra.attachments.core.attachments.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;

class AttachmentStatusFilterTest {
    @Test
    void allowsAnyStatusWithoutStatusCriteria() {
        assertThat(AttachmentStatusFilter.allowedStatuses(
                AttachmentsFilterRequestDTO.builder().build())).isEmpty();
    }

    @Test
    void allowsOnlyTheRequestedStatus() {
        assertThat(AttachmentStatusFilter.allowedStatuses(AttachmentsFilterRequestDTO.builder()
                .status(AttachmentStatus.PUBLISHED)
                .build()))
                .contains(EnumSet.of(AttachmentStatus.PUBLISHED));
    }

    @Test
    void allowsAllButDeletedWhenExcludingDeleted() {
        assertThat(AttachmentStatusFilter.allowedStatuses(AttachmentsFilterRequestDTO.builder()
                .excludeDeleted(true)
                .build()))
                .contains(EnumSet.complementOf(EnumSet.of(AttachmentStatus.DELETED)));
    }

    @Test
    void keepsTheRequestedStatusWhenExcludingDeleted() {
        assertThat(AttachmentStatusFilter.allowedStatuses(AttachmentsFilterRequestDTO.builder()
                .status(AttachmentStatus.DRAFT)
                .excludeDeleted(true)
                .build()))
                .contains(EnumSet.of(AttachmentStatus.DRAFT));
    }

    @Test
    void allowsNoStatusWhenRequestingDeletedButExcludingDeleted() {
        assertThat(AttachmentStatusFilter.allowedStatuses(AttachmentsFilterRequestDTO.builder()
                .status(AttachmentStatus.DELETED)
                .excludeDeleted(true)
                .build()))
                .hasValueSatisfying(statuses -> assertThat(statuses).isEmpty());
    }
}
