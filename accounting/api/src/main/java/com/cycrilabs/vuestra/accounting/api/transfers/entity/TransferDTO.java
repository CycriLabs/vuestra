package com.cycrilabs.vuestra.accounting.api.transfers.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Links the two transactions of money moved between two accounts: the outflow from the source
 * account and the inflow into the destination account. A transaction is missing if the current user
 * may not read its account.
 */
@Getter
@Setter
@NoArgsConstructor
public class TransferDTO extends BaseDTO {
    private UUID id;
    private TransferStatus status;
    private String notes;
    /**
     * Transaction that takes the money from the source account (negative amount).
     */
    private TransactionDTO outflowTransaction;
    /**
     * Transaction that adds the money to the destination account (positive amount).
     */
    private TransactionDTO inflowTransaction;
}
