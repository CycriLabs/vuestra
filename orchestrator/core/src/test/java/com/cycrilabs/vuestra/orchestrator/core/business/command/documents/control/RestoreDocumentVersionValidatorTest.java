package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentVersionDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;

class RestoreDocumentVersionValidatorTest {
    private static final UUID ID = UUID.fromString("0b0f7c0e-6c0f-4b56-9a55-0d6d7f3a1c11");
    private static final List<AttachmentVersionDTO> PREVIOUS_VERSIONS =
            List.of(version(2), version(1));

    @ParameterizedTest
    @EnumSource(value = AttachmentStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "DELETED")
    void acceptsPreviousVersionsOfDocumentsOutsideTheTrash(final AttachmentStatus status) {
        assertThatCode(() -> RestoreDocumentVersionValidator.validate(document(status), 1,
                PREVIOUS_VERSIONS)).doesNotThrowAnyException();
    }

    @Test
    void rejectsDocumentsInTheTrash() {
        assertThatThrownBy(() -> RestoreDocumentVersionValidator.validate(
                document(AttachmentStatus.DELETED), 1, PREVIOUS_VERSIONS))
                .isInstanceOf(ProcessValidationError.class)
                .hasMessage("A version of a document in the trash cannot be restored.");
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 3, 1000 })
    void rejectsTheCurrentAndUnknownVersions(final int version) {
        assertThatThrownBy(() -> RestoreDocumentVersionValidator.validate(
                document(AttachmentStatus.PUBLISHED), version, PREVIOUS_VERSIONS))
                .isInstanceOf(ProcessValidationError.class)
                .hasMessage("Document with ID \"" + ID + "\" has no previous version " + version
                        + ".");
    }

    private static AttachmentDTO document(final AttachmentStatus status) {
        final AttachmentDTO document = new AttachmentDTO();
        document.setId(ID);
        document.setStatus(status);
        document.setVersion(3);
        return document;
    }

    private static AttachmentVersionDTO version(final int number) {
        final AttachmentVersionDTO version = new AttachmentVersionDTO();
        version.setVersion(number);
        return version;
    }
}
