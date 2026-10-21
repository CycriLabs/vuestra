package com.cycrilabs.vuestra.attachments.core.attachments.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.core.attachments.boundary.AttachmentsRepository;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.Attachment;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class AttachmentsServiceImplTest {
    private final Map<UUID, Attachment> attachments = new HashMap<>();
    private final AttachmentsServiceImpl service = new AttachmentsServiceImpl(null, null, null,
            null, new AttachmentsRepository() {
                @Override
                public Attachment findById(final UUID id) {
                    return attachments.get(id);
                }
            });

    @ParameterizedTest
    @EnumSource(AttachmentStatus.class)
    void deleteMarksTheAttachmentAsDeleted(final AttachmentStatus status)
            throws DataNotFoundException {
        final UUID id = givenAttachment(status);

        service.delete(id);

        assertThat(attachments.get(id).getStatus()).isEqualTo(AttachmentStatus.DELETED);
    }

    @Test
    void deleteFailsForUnknownAttachment() {
        assertThatThrownBy(() -> service.delete(UUID.randomUUID()))
                .isInstanceOf(DataNotFoundException.class);
    }

    private UUID givenAttachment(final AttachmentStatus status) {
        final UUID id = UUID.randomUUID();
        final Attachment attachment = new Attachment();
        attachment.setStatus(status);
        attachments.put(id, attachment);
        return id;
    }
}
