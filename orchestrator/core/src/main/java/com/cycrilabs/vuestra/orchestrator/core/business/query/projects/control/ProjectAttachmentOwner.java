package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control;

/**
 * Project or issue owning attachments. An issue is identified by its project slug and business
 * ID; for a project, {@code issueBusinessId} is {@code null}.
 */
public record ProjectAttachmentOwner(String projectSlug, String issueBusinessId) {
    public static ProjectAttachmentOwner project(final String projectSlug) {
        return new ProjectAttachmentOwner(projectSlug, null);
    }

    public static ProjectAttachmentOwner issue(final String projectSlug,
            final String issueBusinessId) {
        return new ProjectAttachmentOwner(projectSlug, issueBusinessId);
    }

    public boolean isIssue() {
        return issueBusinessId != null;
    }
}
