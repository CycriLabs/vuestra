-- Transfers link the outflow transaction of the source account with the inflow transaction of
-- the destination account. Rejected transfers remember pairs that the user declined, so that
-- the matching does not suggest them again.

-- com.cycrilabs.vuestra.accounting.core.transfers.entity.Transfer
CREATE TABLE transfers
(
    -- BaseEntity
    id                     UUID         NOT NULL,
    creator                VARCHAR(255),
    created                TIMESTAMP(6),
    updated                TIMESTAMP(6),
    -- Transfer
    outflow_transaction_id UUID         NOT NULL,
    inflow_transaction_id  UUID         NOT NULL,
    status                 VARCHAR(255) NOT NULL,
    notes                  VARCHAR(32600),

    CONSTRAINT pk_transfers PRIMARY KEY (id),
    CONSTRAINT uk_transfers_outflow_transaction UNIQUE (outflow_transaction_id),
    CONSTRAINT uk_transfers_inflow_transaction UNIQUE (inflow_transaction_id),
    CONSTRAINT ck_transfers_different_transactions
        CHECK (outflow_transaction_id <> inflow_transaction_id),
    CONSTRAINT fk_transfers_outflow_transaction
        FOREIGN KEY (outflow_transaction_id) REFERENCES transactions (id),
    CONSTRAINT fk_transfers_inflow_transaction
        FOREIGN KEY (inflow_transaction_id) REFERENCES transactions (id)
);

-- com.cycrilabs.vuestra.accounting.core.transfers.entity.RejectedTransfer
CREATE TABLE rejected_transfers
(
    -- BaseEntity
    id                     UUID NOT NULL,
    creator                VARCHAR(255),
    created                TIMESTAMP(6),
    updated                TIMESTAMP(6),
    -- RejectedTransfer
    outflow_transaction_id UUID NOT NULL,
    inflow_transaction_id  UUID NOT NULL,

    CONSTRAINT pk_rejected_transfers PRIMARY KEY (id),
    CONSTRAINT uk_rejected_transfers_pair UNIQUE (outflow_transaction_id, inflow_transaction_id),
    CONSTRAINT fk_rejected_transfers_outflow_transaction
        FOREIGN KEY (outflow_transaction_id) REFERENCES transactions (id),
    CONSTRAINT fk_rejected_transfers_inflow_transaction
        FOREIGN KEY (inflow_transaction_id) REFERENCES transactions (id)
);

CREATE INDEX idx_transfers_status
    ON transfers (status);
