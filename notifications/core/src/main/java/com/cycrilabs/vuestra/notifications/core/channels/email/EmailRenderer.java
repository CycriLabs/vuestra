package com.cycrilabs.vuestra.notifications.core.channels.email;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.enterprise.context.ApplicationScoped;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationDeliveryException;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationMessage;

import io.quarkus.qute.Engine;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateException;
import io.quarkus.qute.Variant;

/**
 * Renders the email of a notification from the Qute templates
 * {@code notifications/email/<language>/<type>.subject.txt}, {@code .html} and {@code .txt}, where
 * the type is the {@link NotificationType} in kebab case, e.g. {@code desk-booking-created}.
 * <p>
 * The templates get the {@code name} of the recipient, empty if unknown, and the {@code params}
 * of the notification. Params named {@code date} or ending with {@code Date} hold ISO dates and
 * are formatted for the language. The HTML template is escaped.
 */
@ApplicationScoped
public class EmailRenderer {
    static final String TEMPLATES = "notifications/email/";
    private static final String TEXT = "text/plain";
    private static final String HTML = "text/html";

    private final Engine engine;
    private final Map<String, Template> templates = new ConcurrentHashMap<>();

    public EmailRenderer(final Engine engine) {
        this.engine = engine;
    }

    /**
     * @throws NotificationDeliveryException if a template is missing or cannot be rendered
     */
    public RenderedEmail render(final NotificationMessage message, final Locale locale) {
        final Map<String, Object> data = new HashMap<>();
        final String name = message.recipient().getName();
        data.put("name", name == null ? "" : name);
        data.put("params", params(message.params(), locale));
        try {
            return new RenderedEmail(
                    render(message.type(), locale, "subject.txt", TEXT, data).strip(),
                    render(message.type(), locale, "html", HTML, data),
                    render(message.type(), locale, "txt", TEXT, data));
        } catch (final TemplateException e) {
            throw new NotificationDeliveryException(
                    "Cannot render the email of " + message.type() + ": " + e.getMessage(), e);
        }
    }

    private String render(final NotificationType type, final Locale locale, final String part,
            final String contentType, final Map<String, Object> data) {
        final String path = path(type, locale, part);
        return templates.computeIfAbsent(path, key -> parse(key, locale, contentType))
                .render(data);
    }

    static String path(final NotificationType type, final Locale locale, final String part) {
        return TEMPLATES + locale.getLanguage() + "/"
                + type.name().toLowerCase(Locale.ROOT).replace('_', '-') + "." + part;
    }

    private Template parse(final String path, final Locale locale, final String contentType) {
        try (InputStream in = EmailRenderer.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new NotificationDeliveryException("The email template " + path
                        + " does not exist");
            }
            return engine.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8),
                    new Variant(locale, contentType, StandardCharsets.UTF_8.name()), path);
        } catch (final IOException e) {
            throw new UncheckedIOException("Cannot read the email template " + path, e);
        }
    }

    static Map<String, String> params(final Map<String, String> params, final Locale locale) {
        final DateTimeFormatter dates =
                DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale);
        final Map<String, String> result = new HashMap<>();
        params.forEach((key, value) -> result.put(key, value == null ? ""
                : isDate(key) ? formatDate(value, dates) : value));
        return result;
    }

    private static boolean isDate(final String key) {
        return "date".equals(key) || key.endsWith("Date");
    }

    private static String formatDate(final String value, final DateTimeFormatter dates) {
        try {
            return dates.format(LocalDate.parse(value));
        } catch (final DateTimeParseException e) {
            return value;
        }
    }
}
