package com.cycrilabs.vuestra.attachments.core.attachments.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.attachments.core.attachments.entity.Attachment;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentEntityLink;

class AttachmentLinksTest {
    private final Attachment attachment = new Attachment();

    AttachmentLinksTest() {
        attachment.setBusinessModule("ACCOUNTING");
    }

    @Test
    void linksToAnEntityOfTheModuleOfTheAttachment() {
        AttachmentLinks.add(attachment, "ACCOUNT_TRANSACTION", "1", "alice");

        assertThat(attachment.getEntityLinks()).singleElement().satisfies(link -> {
            assertThat(link.getAttachment()).isSameAs(attachment);
            assertThat(link.getBusinessModule()).isEqualTo("ACCOUNTING");
            assertThat(link.getBusinessType()).isEqualTo("ACCOUNT_TRANSACTION");
            assertThat(link.getBusinessIdentifier()).isEqualTo("1");
            assertThat(link.getCreator()).isEqualTo("alice");
        });
    }

    @Test
    void doesNotRepeatALink() {
        AttachmentLinks.add(attachment, "ACCOUNT_TRANSACTION", "1", "alice");
        AttachmentLinks.add(attachment, "ACCOUNT_TRANSACTION", "1", "bob");

        assertThat(attachment.getEntityLinks()).hasSize(1);
    }

    @Test
    void keepsLinksToOtherEntities() {
        AttachmentLinks.add(attachment, "ACCOUNT_TRANSACTION", "1", "alice");
        AttachmentLinks.add(attachment, "ACCOUNT_TRANSACTION", "2", "alice");
        AttachmentLinks.add(attachment, "ACCOUNT", "1", "alice");

        assertThat(attachment.getEntityLinks())
                .extracting(AttachmentEntityLink::getBusinessIdentifier)
                .containsExactly("1", "2", "1");
    }
}
