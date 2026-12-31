package com.cycrilabs.vuestra.orchestrator.core.business.query.documents.control;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;

/**
 * Limits attachment filters to documents, i.e. attachments of the documents module.
 */
public final class DocumentsFilter {
    private DocumentsFilter() {
    }

    /**
     * Sets the owning module of the filter to the documents module, whatever it was before. All
     * other criteria are kept.
     *
     * @return the given filter
     */
    public static AttachmentsFilterRequestDTO limitToDocuments(
            final AttachmentsFilterRequestDTO filter) {
        filter.setOwningModule(BusinessModule.DOCUMENTS.name());
        return filter;
    }
}
