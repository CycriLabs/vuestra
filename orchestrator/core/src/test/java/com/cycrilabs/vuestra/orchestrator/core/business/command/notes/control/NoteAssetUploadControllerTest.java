package com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control;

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
import com.cycrilabs.vuestra.notes.api.notes.boundary.NotesService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.notes.entity.CreateNoteAssetDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@ExtendWith(MockitoExtension.class)
class NoteAssetUploadControllerTest {
    private static final UUID NOTE_ID = UUID.randomUUID();

    @Mock
    private AttachmentsService attachmentsService;
    @Mock
    private NotesService notesService;
    @InjectMocks
    private NoteAssetUploadController controller;
    @TempDir
    private Path directory;

    @Test
    void linksTheUploadToTheNote() throws Exception {
        when(attachmentsService.saveAttachment(any(InputStream.class),
                any(CreateAttachmentDTO.class))).thenReturn(new AttachmentDTO());

        controller.upload(NOTE_ID, null, upload("sketch.png", "image/png"));

        final CreateAttachmentDTO metaData = savedMetaData();
        assertThat(metaData.getBusinessModule()).isEqualTo("NOTES");
        assertThat(metaData.getBusinessIdentifier()).isEqualTo(NOTE_ID.toString());
        assertThat(metaData.getDisplayName()).isEqualTo("sketch.png");
        assertThat(metaData.getOriginalName()).isEqualTo("sketch.png");
        assertThat(metaData.getMimeType()).isEqualTo("image/png");
    }

    @Test
    void usesTheFileNameOfThePayloadAsDisplayName() throws Exception {
        when(attachmentsService.saveAttachment(any(InputStream.class),
                any(CreateAttachmentDTO.class))).thenReturn(new AttachmentDTO());
        final CreateNoteAssetDTO payload = new CreateNoteAssetDTO();
        payload.setFileName("Sketch");

        controller.upload(NOTE_ID, payload, upload("sketch.png", "image/png"));

        assertThat(savedMetaData().getDisplayName()).isEqualTo("Sketch");
        assertThat(savedMetaData().getOriginalName()).isEqualTo("sketch.png");
    }

    @Test
    void storesNothingForAMissingNote() throws Exception {
        when(notesService.read(NOTE_ID)).thenThrow(new DataNotFoundException("not found"));
        final UploadedFile file = upload("sketch.png", "image/png");

        assertThatThrownBy(() -> controller.upload(NOTE_ID, null, file))
                .isInstanceOf(DataNotFoundException.class);
        verifyNoInteractions(attachmentsService);
    }

    private UploadedFile upload(final String fileName, final String mimeType)
            throws IOException {
        final Path path = Files.writeString(directory.resolve("upload"), "image");
        return new UploadedFile(path, fileName, mimeType, Files.size(path));
    }

    private CreateAttachmentDTO savedMetaData() {
        final ArgumentCaptor<CreateAttachmentDTO> metaData =
                ArgumentCaptor.forClass(CreateAttachmentDTO.class);
        verify(attachmentsService).saveAttachment(any(InputStream.class), metaData.capture());
        return metaData.getValue();
    }
}
