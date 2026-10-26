package com.cycrilabs.vuestra.attachments.api.attachments.entity;

/**
 * Predefined types of documents. The type classifies an attachment for filtering and
 * statistics; it has no further rules attached.
 */
public enum DocumentType {
    CONTRACT,
    INVOICE,
    RECEIPT,
    REPORT,
    CERTIFICATE,
    TECHNICAL_DRAWING,
    CORRESPONDENCE,
    MANUAL,
    OTHER
}
