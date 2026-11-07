package com.cycrilabs.vuestra.notifications.core.channels.email;

import java.nio.charset.StandardCharsets;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationAttachmentDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationRecipientDTO;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationChannel;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationDeliveryException;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationMessage;

import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;

/**
 * Sends notifications by email through the SMTP server of the platform.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class EmailChannel implements NotificationChannel {
    public static final String ID = "email";

    private final EmailConfig config;
    private final EmailRenderer renderer;
    private final Mailer mailer;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean isAvailable() {
        return config.enabled() && config.from().filter(from -> !from.isBlank()).isPresent();
    }

    @Override
    public boolean canReach(final NotificationRecipientDTO recipient) {
        return recipient.getEmail() != null && !recipient.getEmail().isBlank();
    }

    @Override
    public void send(final NotificationMessage message) {
        final RenderedEmail email = renderer.render(message, config.locale());
        final Mail mail = Mail.withHtml(message.recipient().getEmail(), email.subject(),
                        email.html())
                .setText(email.text())
                .setFrom(config.from().orElseThrow());
        for (final NotificationAttachmentDTO attachment : message.attachments()) {
            mail.addAttachment(attachment.getFilename(),
                    attachment.getContent().getBytes(StandardCharsets.UTF_8),
                    attachment.getContentType());
        }
        try {
            mailer.send(mail);
        } catch (final RuntimeException e) {
            throw new NotificationDeliveryException(
                    "Cannot send the email of notification " + message.id(), e);
        }
    }
}
