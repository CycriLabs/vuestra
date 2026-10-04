package com.cycrilabs.vuestra.accounting.core.transactions.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = AccountBalanceEntry.TABLE_NAME)
public class AccountBalanceEntry extends BaseEntity {
    public static final String TABLE_NAME = "account_balance_entries";
    public static final String COLUMN_ACCOUNT_ID = "account_id";
    public static final String COLUMN_TRANSACTION_ID = "transaction_id";

    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal balance;
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal change;

    @Column(name = COLUMN_ACCOUNT_ID, insertable = false, updatable = false)
    private UUID accountId;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_ACCOUNT_ID, foreignKey = @ForeignKey(name = "fk_account"))
    private Account account;
    @Column(name = COLUMN_TRANSACTION_ID, insertable = false, updatable = false)
    private UUID transactionId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_TRANSACTION_ID, foreignKey = @ForeignKey(name = "fk_transaction"))
    private Transaction transaction;
}
