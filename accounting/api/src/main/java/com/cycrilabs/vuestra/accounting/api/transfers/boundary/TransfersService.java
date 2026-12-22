package com.cycrilabs.vuestra.accounting.api.transfers.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransferTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.ConfirmTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.LinkTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.MatchTransfersDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransfersFilterDTO;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface TransfersService {
    /**
     * Moves money between two accounts by creating both transactions and a confirmed transfer.
     */
    TransferDTO create(TransferTransactionDTO payload) throws DataNotFoundException;

    /**
     * Links two existing transactions as a confirmed transfer.
     */
    TransferDTO link(LinkTransferDTO payload) throws DataNotFoundException;

    void confirm(UUID id, ConfirmTransferDTO payload) throws DataNotFoundException;

    /**
     * Rejects a pending transfer: removes it, resets both transactions to standard and
     * remembers the pair so that the matching does not suggest it again.
     */
    void reject(UUID id) throws DataNotFoundException;

    /**
     * Suggests pending transfers for unlinked transactions that look like the two sides of a
     * transfer, among the accounts the context may change.
     *
     * @return the created pending transfers
     */
    ListDTO<TransferDTO> match(MatchTransfersDTO payload, AccessContext context);

    /**
     * The transfers with at least one account the context may read; the transaction of an account
     * it may not read is missing.
     */
    ListDTO<TransferDTO> read(TransfersFilterDTO filter, AccessContext context);

    /**
     * The transfer; the transaction of an account the context may not read is missing.
     *
     * @throws DataNotFoundException
     *         if it does not exist or the context may read neither account
     */
    TransferDTO read(UUID id, AccessContext context) throws DataNotFoundException;
}
