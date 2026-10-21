package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control;

/**
 * Meta data of an uploaded project or issue attachment. If {@code displayName} is blank, the
 * original file name is used.
 */
public record ProjectAttachmentMetaData(String originalName, String mimeType,
        String displayName) {
}
