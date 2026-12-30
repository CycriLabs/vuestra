package com.cycrilabs.vuestra.attachments.core.attachments.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentVersionDTO;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentVersion;

class AttachmentMapperTest {
    private final AttachmentMapper mapper = new AttachmentMapperImpl();

    @Test
    void describesTheContentOfAVersionAsNewContentOfTheGivenUser() {
        final CreateAttachmentVersionDTO content =
                mapper.toCreateVersionDTO(version(), "restorer@example.com");

        assertThat(content.getCreator()).isEqualTo("restorer@example.com");
        assertThat(content.getOriginalName()).isEqualTo("contract.pdf");
        assertThat(content.getMimeType()).isEqualTo("application/pdf");
        assertThat(content.getSize()).isEqualTo(42);
        assertThat(content.getContentHash()).isEqualTo("abc");
    }

    @Test
    void doesNotFallBackToTheUploaderOfTheVersion() {
        assertThat(mapper.toCreateVersionDTO(version(), null).getCreator()).isNull();
    }

    private static AttachmentVersion version() {
        final AttachmentVersion version = new AttachmentVersion();
        version.setCreator("uploader@example.com");
        version.setVersion(1);
        version.setOriginalName("contract.pdf");
        version.setFileType("application/pdf");
        version.setSize(42);
        version.setContentHash("abc");
        return version;
    }
}
