package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AttachReceiptDTO {
    /**
     * Transaction the receipt is attached to.
     */
    @NotNull
    private UUID transactionId;
}
