package com.cycrilabs.vuestra.mcp.core.infrastructure;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Builds links into vuestra-ui for tool results, so the user can open what a tool returned. All
 * links are {@code null} if no UI base URL is configured.
 */
@ApplicationScoped
public class UiLinks {
    private final Optional<String> baseUrl;

    UiLinks(@ConfigProperty(name = "vuestra.mcp.ui-base-url") final Optional<String> baseUrl) {
        this.baseUrl = baseUrl.map(String::strip)
                .filter(url -> !url.isEmpty())
                .map(url -> url.endsWith("/") ? url.substring(0, url.length() - 1) : url);
    }

    public String project(final String slug) {
        return slug == null ? null
                            : baseUrl.map(url -> url + "/projects/" + encode(slug)).orElse(null);
    }

    public String issue(final String slug, final String businessId) {
        final String project = project(slug);
        return project == null || businessId == null ? null
                                                     : project + "/issues/" + encode(businessId);
    }

    private static String encode(final String segment) {
        return URLEncoder.encode(segment, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
