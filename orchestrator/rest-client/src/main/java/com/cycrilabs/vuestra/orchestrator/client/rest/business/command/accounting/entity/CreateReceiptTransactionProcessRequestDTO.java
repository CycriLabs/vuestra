package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.entity;

import lombok.Getter;
import lombok.Setter;

import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

/**
 * Everything about the transaction is read from the receipt, so a {@code payload} part is
 * accepted but not evaluated.
 */
@Getter
@Setter
public class CreateReceiptTransactionProcessRequestDTO {
    /**
     * The receipt; its name and content type become the original name and MIME type of the
     * attachment.
     */
    @RestForm("receipt")
    private FileUpload receipt;
}
