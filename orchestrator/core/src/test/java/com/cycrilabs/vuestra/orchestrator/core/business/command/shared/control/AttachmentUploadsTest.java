package com.cycrilabs.vuestra.orchestrator.core.business.command.shared.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verifyNoInteractions;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;

@ExtendWith(MockitoExtension.class)
class AttachmentUploadsTest {
    @Mock
    private AttachmentsService attachmentsService;
    @TempDir
    private Path directory;

    private final ArgumentCaptor<CreateAttachmentDTO> metaData =
            ArgumentCaptor.forClass(CreateAttachmentDTO.class);
    private String storedContent;

    @BeforeEach
    void storeContent() {
        // lenient as not every test stores a file
        lenient()
                .when(attachmentsService.saveAttachment(any(InputStream.class),
                        metaData.capture()))
                .thenAnswer(invocation -> {
                    try (InputStream content = invocation.getArgument(0)) {
                        storedContent = new String(content.readAllBytes(),
                                StandardCharsets.UTF_8);
                    }
                    return new AttachmentDTO();
                });
    }

    @Test
    void streamsTheUploadedFile() throws IOException {
        final UploadedFile file = upload("report.pdf", "application/pdf", "content");

        AttachmentUploads.save(attachmentsService, file, new CreateAttachmentDTO());

        assertThat(storedContent).isEqualTo("content");
        assertThat(metaData.getValue().getSize()).isEqualTo(7L);
    }

    @Test
    void takesNameAndMimeTypeFromTheUpload() throws IOException {
        final CreateAttachmentDTO given = new CreateAttachmentDTO();
        given.setOriginalName("other.txt");
        given.setMimeType("text/plain");

        AttachmentUploads.save(attachmentsService,
                upload("report.pdf", "application/pdf", "content"), given);

        assertThat(metaData.getValue().getOriginalName()).isEqualTo("report.pdf");
        assertThat(metaData.getValue().getDisplayName()).isEqualTo("report.pdf");
        assertThat(metaData.getValue().getMimeType()).isEqualTo("application/pdf");
    }

    @Test
    void keepsTheGivenDisplayName() throws IOException {
        final CreateAttachmentDTO given = new CreateAttachmentDTO();
        given.setDisplayName("Quarterly report");

        AttachmentUploads.save(attachmentsService,
                upload("report.pdf", "application/pdf", "content"), given);

        assertThat(metaData.getValue().getDisplayName()).isEqualTo("Quarterly report");
    }

    @Test
    void fallsBackToTheGivenMimeType() throws IOException {
        final CreateAttachmentDTO given = new CreateAttachmentDTO();
        given.setMimeType("text/markdown");

        AttachmentUploads.save(attachmentsService, upload("notes.md", "", "# notes"), given);

        assertThat(metaData.getValue().getMimeType()).isEqualTo("text/markdown");
    }

    @Test
    void fallsBackToOctetStreamWithoutMimeType() throws IOException {
        AttachmentUploads.save(attachmentsService, upload("data.bin", null, "data"),
                new CreateAttachmentDTO());

        assertThat(metaData.getValue().getMimeType()).isEqualTo("application/octet-stream");
    }

    @Test
    void rejectsTooLargeFilesWithoutReadingThem() {
        // the file does not exist, so reading it would fail
        final UploadedFile file = new UploadedFile(directory.resolve("missing"), "large.bin",
                "application/octet-stream", AttachmentUploads.MAX_SIZE + 1);

        assertThatThrownBy(() -> AttachmentUploads.save(attachmentsService, file,
                new CreateAttachmentDTO()))
                .isInstanceOfSatisfying(ClientErrorException.class,
                        e -> assertThat(e.getResponse().getStatus())
                                .isEqualTo(Response.Status.REQUEST_ENTITY_TOO_LARGE
                                        .getStatusCode()));
        verifyNoInteractions(attachmentsService);
    }

    @Test
    void requiresAFile() {
        assertThatThrownBy(() -> AttachmentUploads.save(attachmentsService, null,
                new CreateAttachmentDTO()))
                .isInstanceOf(BadRequestException.class);
        verifyNoInteractions(attachmentsService);
    }

    @Test
    void requiresAFileName() throws IOException {
        final UploadedFile file = upload(" ", "text/plain", "content");

        assertThatThrownBy(() -> AttachmentUploads.save(attachmentsService, file,
                new CreateAttachmentDTO()))
                .isInstanceOf(BadRequestException.class);
        verifyNoInteractions(attachmentsService);
    }

    private UploadedFile upload(final String fileName, final String mimeType,
            final String content) throws IOException {
        final Path path = Files.writeString(directory.resolve("upload"), content);
        return new UploadedFile(path, fileName, mimeType, Files.size(path));
    }
}
