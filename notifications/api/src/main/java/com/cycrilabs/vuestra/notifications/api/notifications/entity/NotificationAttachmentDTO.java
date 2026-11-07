package com.cycrilabs.vuestra.notifications.api.notifications.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A text file sent along with a notification, e.g. a calendar event. Channels that cannot send
 * files ignore it.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationAttachmentDTO {
    @NotBlank
    private String filename;
    /**
     * Media type of the content, including parameters, e.g.
     * {@code text/calendar; method=REQUEST; charset=UTF-8}.
     */
    @NotBlank
    private String contentType;
    @NotNull
    private String content;
}
