package com.cycrilabs.vuestra.accounting.core.accounts.entity;

import java.math.BigDecimal;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountStatus;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountType;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.accounting.core.institutions.entity.Institution;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "accounts")
@NamedQuery(name = Account.FIND_ALL, query = "SELECT a FROM Account a")
@NamedQuery(name = Account.COUNT_ALL, query = "SELECT COUNT(a) FROM Account a")
public class Account extends BaseEntity {
    public static final String FIND_ALL = "Account.findAll";
    public static final String COUNT_ALL = "Account.countAll";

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
    /**
     * Current balance; calculated from the entries by the balance engine and never set directly.
     */
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal balance = BigDecimal.ZERO;
    /**
     * Cash part of the current {@link #balance}.
     */
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal cashBalance = BigDecimal.ZERO;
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
}
