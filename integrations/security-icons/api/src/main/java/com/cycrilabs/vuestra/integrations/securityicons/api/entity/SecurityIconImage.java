package com.cycrilabs.vuestra.integrations.securityicons.api.entity;

/**
 * Image read from a security icon provider.
 *
 * @param mediaType
 *         media type, e.g. {@code image/png}
 * @param content
 *         the image
 */
public record SecurityIconImage(String mediaType, byte[] content) {
}
