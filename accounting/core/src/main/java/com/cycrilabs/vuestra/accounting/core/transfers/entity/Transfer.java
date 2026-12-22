package com.cycrilabs.vuestra.accounting.core.transfers.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferStatus;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Links the outflow transaction of the source account with the inflow transaction of the
 * destination account. A transaction is part of at most one transfer.
 */
@Getter
@Setter
@Entity
@Table(name = "transfers")
@NamedQuery(name = Transfer.FIND_BY_TRANSACTION, query = """
        SELECT t FROM Transfer t
        WHERE t.outflowTransaction = :transaction OR t.inflowTransaction = :transaction""")
@NamedQuery(name = Transfer.FIND_MATCH_CANDIDATES, query = """
        SELECT t FROM Transaction t
        WHERE t.accountId IN :accountIds
            AND t.status = :status
            AND t.kind IN :kinds
            AND t.date >= :since
            AND NOT EXISTS (
                SELECT 1 FROM Transfer tr
                WHERE tr.outflowTransaction = t OR tr.inflowTransaction = t)""")
public class Transfer extends BaseEntity {
    public static final String FIND_BY_TRANSACTION = "Transfer.findByTransaction";
    public static final String FIND_MATCH_CANDIDATES = "Transfer.findMatchCandidates";

    public static final String COLUMN_OUTFLOW_TRANSACTION_ID = "outflow_transaction_id";
    public static final String COLUMN_INFLOW_TRANSACTION_ID = "inflow_transaction_id";

    @NotNull
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_OUTFLOW_TRANSACTION_ID, unique = true,
            foreignKey = @ForeignKey(name = "fk_transfers_outflow_transaction"))
    private Transaction outflowTransaction;
    @NotNull
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_INFLOW_TRANSACTION_ID, unique = true,
            foreignKey = @ForeignKey(name = "fk_transfers_inflow_transaction"))
    private Transaction inflowTransaction;
    @NotNull
    @Enumerated(EnumType.STRING)
    private TransferStatus status;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String notes;
}
