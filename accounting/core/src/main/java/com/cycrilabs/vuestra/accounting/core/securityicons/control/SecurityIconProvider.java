package com.cycrilabs.vuestra.accounting.core.securityicons.control;

import java.util.Optional;

/**
 * Source of icons of securities, e.g. the company logos of Logo.dev. Implementations are CDI
 * beans and are selected by their {@link #id()} with
 * {@code vuestra.accounting.security-icons.provider}. They map the identifiers of a security to
 * their own and keep their credentials and settings to themselves; clients only load the icons
 * stored by {@link SecurityIcons}.
 */
public interface SecurityIconProvider {
    String id();

    /**
     * Whether the provider is configured to read icons, e.g. has its credentials; an unavailable
     * provider is treated like disabled icons.
     */
    default boolean isAvailable() {
        return true;
    }

    /**
     * Reads the icon of the security; empty if the identifiers are not enough to resolve one or
     * the provider has none.
     *
     * @throws RuntimeException if the provider cannot be reached or its response is invalid; the
     *         icon is then looked up again with the next request
     */
    Optional<SecurityIconImage> fetch(SecurityIdentifiers identifiers);
}
