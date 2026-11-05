package com.cycrilabs.vuestra.notifications.core.channels.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class NotificationChannelsTest {
    private final RecordingChannel email = new RecordingChannel("email");
    private final RecordingChannel chat = new RecordingChannel("chat");

    private Stream<NotificationChannel> channels() {
        return Stream.of(email, chat);
    }

    @Test
    void listsTheAvailableChannels() {
        chat.available = false;

        assertThat(NotificationChannels.available(channels())).containsExactly(email);
    }

    @Test
    void findsTheChannelOfTheId() {
        assertThat(NotificationChannels.find("chat", channels())).containsSame(chat);
    }

    @Test
    void findsNoUnavailableChannel() {
        chat.available = false;

        assertThat(NotificationChannels.find("chat", channels())).isEmpty();
    }

    @Test
    void findsNoUnknownChannel() {
        assertThat(NotificationChannels.find("unknown", channels())).isEmpty();
    }
}
