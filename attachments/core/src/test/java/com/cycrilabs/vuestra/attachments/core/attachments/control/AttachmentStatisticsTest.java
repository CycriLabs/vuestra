package com.cycrilabs.vuestra.attachments.core.attachments.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatisticsDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.DocumentType;
import com.cycrilabs.vuestra.attachments.core.attachments.control.AttachmentStatistics.Group;

class AttachmentStatisticsTest {
    @Test
    void sumsUpGroups() {
        final AttachmentStatisticsDTO result = AttachmentStatistics.of(List.of(
                new Group(AttachmentStatus.DRAFT, DocumentType.INVOICE, 2, 300),
                new Group(AttachmentStatus.PUBLISHED, DocumentType.INVOICE, 1, 100),
                new Group(AttachmentStatus.PUBLISHED, null, 3, 50)));

        assertThat(result.getCount()).isEqualTo(6);
        assertThat(result.getTotalSize()).isEqualTo(450);
        assertThat(result.getUnclassified()).isEqualTo(3);
        assertThat(result.getByStatus()).containsOnly(
                entry(AttachmentStatus.DRAFT, Long.valueOf(2)),
                entry(AttachmentStatus.PUBLISHED, Long.valueOf(4)));
        assertThat(result.getByDocumentType())
                .containsOnly(entry(DocumentType.INVOICE, Long.valueOf(3)));
    }

    @Test
    void countsDeletedAttachmentsByStatusOnly() {
        final AttachmentStatisticsDTO result = AttachmentStatistics.of(List.of(
                new Group(AttachmentStatus.DELETED, DocumentType.CONTRACT, 2, 1000)));

        assertThat(result.getCount()).isZero();
        assertThat(result.getTotalSize()).isZero();
        assertThat(result.getUnclassified()).isZero();
        assertThat(result.getByDocumentType()).isEmpty();
        assertThat(result.getByStatus())
                .containsOnly(entry(AttachmentStatus.DELETED, Long.valueOf(2)));
    }

    @Test
    void isEmptyWithoutAttachments() {
        final AttachmentStatisticsDTO result = AttachmentStatistics.of(List.of());

        assertThat(result.getCount()).isZero();
        assertThat(result.getByStatus()).isEmpty();
    }
}
