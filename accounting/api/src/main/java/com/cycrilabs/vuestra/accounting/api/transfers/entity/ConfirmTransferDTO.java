package com.cycrilabs.vuestra.accounting.api.transfers.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Confirms a pending transfer.
 */
@Getter
@Setter
@NoArgsConstructor
public class ConfirmTransferDTO {
    /**
     * Optional notes; existing notes are kept if not provided.
     */
    private String notes;
}
