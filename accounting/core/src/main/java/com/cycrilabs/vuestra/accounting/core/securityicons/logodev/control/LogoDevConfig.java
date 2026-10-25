package com.cycrilabs.vuestra.accounting.core.securityicons.logodev.control;

import java.util.Optional;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.accounting.security-icons.logo-dev")
public interface LogoDevConfig {
    /**
     * Base URL of the Logo.dev image CDN.
     */
    @WithDefault("https://img.logo.dev")
    String url();

    /**
     * Publishable key ({@code pk_...}) of Logo.dev. It is part of the icon URLs, as Logo.dev
     * intends; restrict it to the domains of the clients in the Logo.dev dashboard. Never
     * configure the secret key ({@code sk_...}) here. No icons are resolved without a key.
     */
    Optional<String> token();

    /**
     * Width and height of the icons in pixels.
     */
    @WithDefault("128")
    int size();

    /**
     * Image format of the icons: {@code png} or {@code webp} with transparency, or {@code jpg}.
     */
    @WithDefault("png")
    String format();

    /**
     * Whether Logo.dev serves a generated monogram for a security without a logo; otherwise it
     * answers 404 and the client shows its own fallback icon.
     */
    @WithDefault("false")
    boolean monogramFallback();
}
