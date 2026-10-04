package com.cycrilabs.vuestra.accounting.api.transfers.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Links two existing transactions as a confirmed transfer.
 */
@Getter
@Setter
@NoArgsConstructor
public class LinkTransferDTO {
    /**
     * Transaction that takes the money from the source account (negative amount).
     */
    @NotNull
    private UUID outflowTransactionId;
    /**
     * Transaction that adds the money to the destination account (positive amount).
     */
    @NotNull
    private UUID inflowTransactionId;
    private String notes;
}
