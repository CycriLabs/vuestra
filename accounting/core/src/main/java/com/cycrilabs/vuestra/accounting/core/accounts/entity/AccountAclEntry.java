package com.cycrilabs.vuestra.accounting.core.accounts.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;

/**
 * An entry of the access control list of an account. Balances, entries and transfers have no
 * entries of their own; they are accessible as far as their account is.
 */
@Getter
@Setter
@Entity
@Table(name = "account_acl", uniqueConstraints = @UniqueConstraint(
        name = "uk_account_acl_principal",
        columnNames = { "account_id", "principal_type", "principal_id" }))
public class AccountAclEntry extends AclEntryBase {
    /**
     * Attribute name of {@link #account}, e.g. for Criteria queries.
     */
    public static final String ACCOUNT = "account";

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", foreignKey = @ForeignKey(name = "fk_account_acl_account"))
    private Account account;
}
