package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DiscardDraftTransactionDTO {
    private UUID transactionId;
}
