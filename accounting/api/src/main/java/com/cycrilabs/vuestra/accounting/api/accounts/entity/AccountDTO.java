package com.cycrilabs.vuestra.accounting.api.accounts.entity;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.institutions.entity.InstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class AccountDTO extends BaseDTO {
    /**
     * Internal unique identifier of the account. Can be used to reference the account in the
     * system.
     */
    private UUID id;
    /**
     * Each account can have a name that is freely chosen by the user.
     */
    private String name;
    /**
     * The description of the account can be used to store additional information about the account.
     */
    private String description;
    private AccountType type;
    /**
     * Optional free-text refinement of the type, e.g. "checking" or "savings" for a
     * {@link AccountType#DEPOSITORY} account.
     */
    private String subtype;
    /**
     * Asset class of a valuable asset, e.g. {@link AssetClass#REAL_ESTATE} for a property. Only
     * for asset accounts.
     */
    private AssetClass assetClass;
    private AssetSubClass assetSubClass;
    private String currency;
    private AccountStatus status;
    private InstitutionDTO institution;
    /**
     * Current balance of the account (cash and non-cash). For liabilities, a positive balance is
     * the amount owed.
     */
    private BigDecimal balance;
    /**
     * Cash part of the {@link #balance}, e.g. the uninvested cash of an investment account.
     */
    private BigDecimal cashBalance;
    /**
     * Details of a {@link AccountType#CREDIT_CARD} account.
     */
    private CreditCardDetailsDTO creditCard;
    /**
     * Details of a {@link AccountType#LOAN} account.
     */
    private LoanDetailsDTO loan;
    /**
     * Details of a {@link AccountType#PROPERTY} account.
     */
    private PropertyDetailsDTO property;
    /**
     * Details of a {@link AccountType#VEHICLE} account.
     */
    private VehicleDetailsDTO vehicle;
    private PrincipalType ownerType;
    /**
     * Person or organization that owns the account; missing for accounts without owner.
     */
    private UUID ownerId;
    private Visibility visibility;
    /**
     * The effective permission of the current user on the account.
     */
    private Permission myPermission;

    /**
     * Derived from the {@link #type}.
     */
    public AccountClassification getClassification() {
        return type == null ? null : type.classification();
    }

    /**
     * Derived from the {@link #type}.
     */
    public AccountBalanceType getBalanceType() {
        return type == null ? null : type.balanceType();
    }
}
