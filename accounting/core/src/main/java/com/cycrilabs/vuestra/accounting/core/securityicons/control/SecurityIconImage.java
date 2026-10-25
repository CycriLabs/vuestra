package com.cycrilabs.vuestra.accounting.core.securityicons.control;

/**
 * Image read from a {@link SecurityIconProvider}.
 *
 * @param mediaType
 *         media type, e.g. {@code image/png}
 * @param content
 *         the image
 */
public record SecurityIconImage(String mediaType, byte[] content) {
}
