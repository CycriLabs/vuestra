package com.cycrilabs.vuestra.attachments.core.attachments.control;

import com.cycrilabs.vuestra.attachments.core.attachments.entity.Attachment;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentEntityLink;

/**
 * Links attachments to entities of their own business module.
 */
final class AttachmentLinks {
    private AttachmentLinks() {
    }

    /**
     * Links the attachment to the entity unless it is linked to it already.
     */
    static void add(final Attachment attachment, final String businessType,
            final String businessIdentifier, final String creator) {
        final String businessModule = attachment.getBusinessModule();
        final boolean linked = attachment.getEntityLinks()
                .stream()
                .anyMatch(link -> link.getBusinessModule().equals(businessModule)
                        && link.getBusinessType().equals(businessType)
                        && link.getBusinessIdentifier().equals(businessIdentifier));
        if (linked) {
            return;
        }

        final AttachmentEntityLink link = new AttachmentEntityLink();
        link.setAttachment(attachment);
        link.setBusinessModule(businessModule);
        link.setBusinessType(businessType);
        link.setBusinessIdentifier(businessIdentifier);
        link.setCreator(creator);
        attachment.getEntityLinks().add(link);
    }
}
