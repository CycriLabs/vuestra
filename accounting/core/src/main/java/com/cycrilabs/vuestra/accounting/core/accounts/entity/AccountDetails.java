package com.cycrilabs.vuestra.accounting.core.accounts.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;

import lombok.Getter;
import lombok.Setter;

/**
 * Base class for type-specific account details. A details row shares its primary key with the
 * {@link Account} it belongs to, so each account has at most one details row per type table.
 */
@Getter
@Setter
@MappedSuperclass
public abstract class AccountDetails {
    public static final String COLUMN_ACCOUNT_ID = "account_id";

    @Id
    @Column(name = COLUMN_ACCOUNT_ID)
    private UUID id;
    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_ACCOUNT_ID)
    private Account account;
}
