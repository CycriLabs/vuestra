package com.cycrilabs.vuestra.notifications.core.channels.email;

/**
 * Email of a notification with an HTML body and a plain text alternative.
 */
public record RenderedEmail(String subject, String html, String text) {
}
