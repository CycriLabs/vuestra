package com.cycrilabs.vuestra.accounting.core.accounts.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.envers.Audited;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountStatus;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountType;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.accounting.core.institutions.entity.Institution;
import com.cycrilabs.vuestra.acl.ext.entity.AccessControlled;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "accounts")
@NamedQuery(name = Account.FIND_BY_IDS, query = "SELECT a FROM Account a WHERE a.id IN :ids")
public class Account extends BaseEntity implements AccessControlled {
    public static final String FIND_BY_IDS = "Account.findByIds";

    public static final String COLUMN_INSTITUTION_ID = "institution_id";

    @NotNull
    private String name;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String description;
    /**
     * Type of the account; immutable after creation.
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(updatable = false)
    private AccountType type;
    private String subtype;
    /**
     * Asset class of a valuable asset; only for asset accounts.
     */
    @Enumerated(EnumType.STRING)
    private AssetClass assetClass;
    @Enumerated(EnumType.STRING)
    private AssetSubClass assetSubClass;
    @NotNull
    @Column(length = 3)
    private String currency;
    @NotNull
    @Enumerated(EnumType.STRING)
    private AccountStatus status;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_INSTITUTION_ID, foreignKey = @ForeignKey(name = "fk_institution"))
    private Institution institution;
    @OneToOne(mappedBy = "account", fetch = FetchType.LAZY, cascade = CascadeType.ALL,
            orphanRemoval = true)
    private CreditCardDetails creditCard;
    @OneToOne(mappedBy = "account", fetch = FetchType.LAZY, cascade = CascadeType.ALL,
            orphanRemoval = true)
    private LoanDetails loan;
    @OneToOne(mappedBy = "account", fetch = FetchType.LAZY, cascade = CascadeType.ALL,
            orphanRemoval = true)
    private PropertyDetails property;
    @OneToOne(mappedBy = "account", fetch = FetchType.LAZY, cascade = CascadeType.ALL,
            orphanRemoval = true)
    private VehicleDetails vehicle;
    /**
     * Owner of the account; empty for accounts created before ownership existed.
     */
    @Audited
    @Embedded
    private Ownership ownership;
    @Audited
    @NotNull
    @Enumerated(EnumType.STRING)
    private Visibility visibility;
    @BatchSize(size = 50)
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AccountAclEntry> aclEntries = new ArrayList<>();

    /**
     * Add an ACL entry with the principal and permission of the grant.
     */
    public void addAclEntry(final Grant grant) {
        final AccountAclEntry entry = new AccountAclEntry();
        entry.apply(grant);
        entry.setAccount(this);
        aclEntries.add(entry);
    }
}
