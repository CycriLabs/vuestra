package com.cycrilabs.vuestra.notifications.core.channels.email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationAttachmentDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationRecipientDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationDeliveryException;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationMessage;

import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;

class EmailChannelTest {
    private static final String FROM = "Vuestra <noreply@example.com>";

    private final RecordingMailer mailer = new RecordingMailer();

    private EmailChannel channel(final boolean enabled, final String from) {
        return new EmailChannel(new TestConfig(enabled, Optional.ofNullable(from)),
                new EmailRenderer(EmailTestSupport.engine()), mailer);
    }

    @Test
    void isAvailableIfEnabledWithSender() {
        assertThat(channel(true, FROM).isAvailable()).isTrue();
        assertThat(channel(false, FROM).isAvailable()).isFalse();
        assertThat(channel(true, null).isAvailable()).isFalse();
        assertThat(channel(true, " ").isAvailable()).isFalse();
    }

    @Test
    void reachesOnlyRecipientsWithEmail() {
        final EmailChannel channel = channel(true, FROM);
        final UUID person = UUID.randomUUID();

        assertThat(channel.canReach(new NotificationRecipientDTO(person, "a@example.com", null)))
                .isTrue();
        assertThat(channel.canReach(new NotificationRecipientDTO(person, null, null))).isFalse();
        assertThat(channel.canReach(new NotificationRecipientDTO(person, "", null))).isFalse();
    }

    @Test
    void sendsTheRenderedEmailToTheRecipient() {
        channel(true, FROM).send(EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_CREATED, "Alice Doe"));

        assertThat(mailer.sent).singleElement().satisfies(mail -> {
            assertThat(mail.getTo()).containsExactly("alice@example.com");
            assertThat(mail.getFrom()).isEqualTo(FROM);
            assertThat(mail.getSubject()).startsWith("Buchung bestätigt: Platz A-12");
            assertThat(mail.getHtml()).contains("<html lang=\"de\">");
            assertThat(mail.getText()).startsWith("Hallo Alice Doe,");
        });
    }

    @Test
    void attachesTheFilesOfTheNotification() {
        final NotificationMessage message = EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_CREATED, "Alice Doe");
        channel(true, FROM).send(new NotificationMessage(message.id(), message.type(),
                message.recipient(), message.organizationId(), message.params(),
                List.of(new NotificationAttachmentDTO("booking.ics",
                        "text/calendar; method=REQUEST; charset=UTF-8", "BEGIN:VCALENDAR"))));

        assertThat(mailer.sent).singleElement().satisfies(mail ->
                assertThat(mail.getAttachments()).singleElement().satisfies(attachment -> {
                    assertThat(attachment.getName()).isEqualTo("booking.ics");
                    assertThat(attachment.getContentType())
                            .isEqualTo("text/calendar; method=REQUEST; charset=UTF-8");
                }));
    }

    @Test
    void reportsAFailedSendAsDeliveryError() {
        mailer.failure = new IllegalStateException("Connection refused");

        assertThatThrownBy(() -> channel(true, FROM).send(EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_CREATED, "Alice Doe")))
                .isInstanceOf(NotificationDeliveryException.class)
                .hasRootCauseMessage("Connection refused");
    }

    private static final class RecordingMailer implements Mailer {
        private final List<Mail> sent = new ArrayList<>();
        private RuntimeException failure;

        @Override
        public void send(final Mail... mails) {
            if (failure != null) {
                throw failure;
            }
            sent.addAll(List.of(mails));
        }
    }

    private record TestConfig(boolean enabled, Optional<String> from) implements EmailConfig {
        @Override
        public Locale locale() {
            return Locale.GERMAN;
        }
    }
}
