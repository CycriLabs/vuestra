package com.cycrilabs.vuestra.accounting.core.securityicons.logodev.control;

import java.time.Duration;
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
     * Publishable key ({@code pk_...}) of Logo.dev; it is only used by the backend and never
     * reaches clients. No icons are read without a key.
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
     * Whether a generated monogram of Logo.dev is stored for a security without a logo;
     * otherwise the security has no icon and clients show their own fallback.
     */
    @WithDefault("false")
    boolean monogramFallback();

    /**
     * Timeout of a request to Logo.dev.
     */
    @WithDefault("10S")
    Duration timeout();
}
