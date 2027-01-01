package com.cycrilabs.vuestra.nexus.core.receipts.control;

/**
 * An image as it is sent to the AI model, with the MIME type of its content.
 */
record ModelImage(byte[] content, String mimeType) {
}
