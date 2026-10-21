package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.projects.boundary.ProjectsService;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@ExtendWith(MockitoExtension.class)
class ProjectAttachmentsControllerTest {
    @Mock
    private AttachmentsService attachmentsService;
    @Mock
    private ProjectsService projectsService;
    @Mock
    private ProjectIssuesService projectIssuesService;
    @InjectMocks
    private ProjectAttachmentsController controller;
    @TempDir
    private Path directory;

    @Test
    void linksTheUploadToTheIssue() throws Exception {
        final IssueDTO issue = new IssueDTO();
        issue.setId(UUID.randomUUID());
        when(projectIssuesService.read("eam", "EAM-1")).thenReturn(issue);
        when(attachmentsService.saveAttachment(any(InputStream.class),
                any(CreateAttachmentDTO.class))).thenReturn(new AttachmentDTO());

        controller.upload(ProjectAttachmentOwner.issue("eam", "EAM-1"),
                upload("log.txt", "text/plain"), "Server log");

        final ArgumentCaptor<CreateAttachmentDTO> metaData =
                ArgumentCaptor.forClass(CreateAttachmentDTO.class);
        verify(attachmentsService).saveAttachment(any(InputStream.class), metaData.capture());
        assertThat(metaData.getValue().getBusinessModule()).isEqualTo("PROJECTS");
        assertThat(metaData.getValue().getBusinessType()).isEqualTo("ISSUE");
        assertThat(metaData.getValue().getBusinessIdentifier())
                .isEqualTo(issue.getId().toString());
        assertThat(metaData.getValue().getDisplayName()).isEqualTo("Server log");
        assertThat(metaData.getValue().getOriginalName()).isEqualTo("log.txt");
    }

    @Test
    void storesNothingForAMissingProject() throws Exception {
        when(projectsService.read("eam")).thenThrow(new DataNotFoundException("not found"));
        final UploadedFile file = upload("log.txt", "text/plain");

        assertThatThrownBy(() -> controller.upload(ProjectAttachmentOwner.project("eam"), file,
                null))
                .isInstanceOf(DataNotFoundException.class);
        verifyNoInteractions(attachmentsService);
    }

    private UploadedFile upload(final String fileName, final String mimeType)
            throws IOException {
        final Path path = Files.writeString(directory.resolve("upload"), "log");
        return new UploadedFile(path, fileName, mimeType, Files.size(path));
    }
}
