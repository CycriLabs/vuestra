package com.cycrilabs.vuestra.accounting.core.securityicons.control;

import java.util.Optional;

/**
 * Source of icons of securities, e.g. the company logos of Logo.dev. Implementations are CDI
 * beans and are selected by their {@link #id()} with
 * {@code vuestra.accounting.security-icons.provider}. They map the identifiers of a security to
 * their own and keep their credentials and settings to themselves.
 * <p>
 * Implementations that call an external service to resolve an icon should cache their results,
 * because the icon URL is resolved for every security that is read.
 */
public interface SecurityIconProvider {
    String id();

    /**
     * The URL a client loads the icon of the security from; empty if the identifiers are not
     * enough to resolve an icon.
     *
     * @throws RuntimeException if the provider fails; {@link SecurityIcons} then serves no icon
     */
    Optional<String> iconUrl(SecurityIdentifiers identifiers);
}
