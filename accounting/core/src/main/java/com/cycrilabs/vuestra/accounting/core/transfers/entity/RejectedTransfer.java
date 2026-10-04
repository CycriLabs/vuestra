package com.cycrilabs.vuestra.accounting.core.transfers.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Pair of transactions that a user rejected as transfer, so that the matching does not suggest
 * them again.
 */
@Getter
@Setter
@Entity
@Table(name = "rejected_transfers", uniqueConstraints = @UniqueConstraint(
        name = "uk_rejected_transfers_pair",
        columnNames = { "outflow_transaction_id", "inflow_transaction_id" }))
@NamedQuery(name = RejectedTransfer.FIND_ALL, query = "SELECT r FROM RejectedTransfer r")
@NamedQuery(name = RejectedTransfer.DELETE_PAIR, query = """
        DELETE FROM RejectedTransfer r
        WHERE r.outflowTransactionId = :outflow AND r.inflowTransactionId = :inflow""")
public class RejectedTransfer extends BaseEntity {
    public static final String FIND_ALL = "RejectedTransfer.findAll";
    public static final String DELETE_PAIR = "RejectedTransfer.deletePair";

    @NotNull
    private UUID outflowTransactionId;
    @NotNull
    private UUID inflowTransactionId;
}
