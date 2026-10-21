package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

@ExtendWith(MockitoExtension.class)
class DocumentsAttachmentControllerTest {
    @Mock
    private AuthenticatedUser authenticatedUser;
    @Mock
    private AttachmentsService attachmentsService;
    @InjectMocks
    private DocumentsAttachmentController controller;
    @TempDir
    private Path directory;

    @Test
    void storesTheUploadAsDraftDocument() throws IOException {
        when(authenticatedUser.getEmail()).thenReturn("jane@example.com");

        controller.upload(null, upload("contract.pdf", "application/pdf"));

        final CreateAttachmentDTO metaData = savedMetaData();
        assertThat(metaData.getBusinessModule()).isEqualTo("DOCUMENTS");
        assertThat(metaData.getBusinessType()).isEqualTo("DOCUMENT");
        assertThat(metaData.getStatus()).isEqualTo(AttachmentStatus.DRAFT);
        assertThat(metaData.getCreator()).isEqualTo("jane@example.com");
        assertThat(metaData.getDisplayName()).isEqualTo("contract.pdf");
        assertThat(metaData.getOriginalName()).isEqualTo("contract.pdf");
        assertThat(metaData.getMimeType()).isEqualTo("application/pdf");
        assertThat(metaData.getSize()).isEqualTo(8L);
    }

    @Test
    void usesTheDisplayNameOfThePayload() throws IOException {
        final CreateAttachmentDTO payload = new CreateAttachmentDTO();
        payload.setDisplayName("Rental contract");

        controller.upload(payload, upload("contract.pdf", "application/pdf"));

        assertThat(savedMetaData().getDisplayName()).isEqualTo("Rental contract");
    }

    private UploadedFile upload(final String fileName, final String mimeType)
            throws IOException {
        final Path path = Files.writeString(directory.resolve("upload"), "document");
        return new UploadedFile(path, fileName, mimeType, Files.size(path));
    }

    private CreateAttachmentDTO savedMetaData() {
        final ArgumentCaptor<CreateAttachmentDTO> metaData =
                ArgumentCaptor.forClass(CreateAttachmentDTO.class);
        verify(attachmentsService).saveAttachment(any(InputStream.class), metaData.capture());
        return metaData.getValue();
    }
}
