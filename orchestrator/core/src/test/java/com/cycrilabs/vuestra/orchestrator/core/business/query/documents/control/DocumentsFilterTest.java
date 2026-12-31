package com.cycrilabs.vuestra.orchestrator.core.business.query.documents.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.DocumentConstants;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;

class DocumentsFilterTest {
    private static AttachmentDTO attachmentOf(final String businessModule) {
        final AttachmentDTO attachment = new AttachmentDTO();
        attachment.setBusinessModule(businessModule);
        return attachment;
    }

    @Test
    void limitsAnEmptyFilterToDocuments() {
        final AttachmentsFilterRequestDTO filter = DocumentsFilter.limitToDocuments(
                AttachmentsFilterRequestDTO.builder().build());

        assertThat(filter.getOwningModule()).isEqualTo("DOCUMENTS");
    }

    @Test
    void replacesAnotherOwningModule() {
        final AttachmentsFilterRequestDTO filter = DocumentsFilter.limitToDocuments(
                AttachmentsFilterRequestDTO.builder()
                        .owningModule(BusinessModule.PROJECTS.name())
                        .build());

        assertThat(filter.getOwningModule()).isEqualTo("DOCUMENTS");
    }

    @Test
    void keepsTheOtherCriteria() {
        final AttachmentsFilterRequestDTO filter = DocumentsFilter.limitToDocuments(
                AttachmentsFilterRequestDTO.builder()
                        .businessModule("PROJECTS")
                        .businessType("ISSUE")
                        .businessIdentifier("1")
                        .status(AttachmentStatus.PUBLISHED)
                        .search("report")
                        .build());

        assertThat(filter.getBusinessModule()).isEqualTo("PROJECTS");
        assertThat(filter.getBusinessType()).isEqualTo("ISSUE");
        assertThat(filter.getBusinessIdentifier()).isEqualTo("1");
        assertThat(filter.getStatus()).isEqualTo(AttachmentStatus.PUBLISHED);
        assertThat(filter.isExcludeDeleted()).isFalse();
        assertThat(filter.getSearch()).isEqualTo("report");
    }

    @Test
    void onlyAttachmentsOfTheDocumentsModuleAreDocuments() {
        assertThat(DocumentConstants.isDocument(attachmentOf("DOCUMENTS"))).isTrue();
        assertThat(DocumentConstants.isDocument(attachmentOf(null))).isFalse();
        assertThat(Arrays.stream(BusinessModule.values())
                .filter(module -> module != BusinessModule.DOCUMENTS)
                .map(module -> attachmentOf(module.name())))
                .noneMatch(DocumentConstants::isDocument);
    }
}
