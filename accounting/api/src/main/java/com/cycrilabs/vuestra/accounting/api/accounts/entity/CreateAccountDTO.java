package com.cycrilabs.vuestra.accounting.api.accounts.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.validation.constraints.IsoCurrency;

@Getter
@Setter
@NoArgsConstructor
public class CreateAccountDTO {
    /**
     * Each account can have a name that is freely chosen by the user.
     */
    @NotBlank
    private String name;
    /**
     * The description of the account can be used to store additional information.
     */
    private String description;
    /**
     * Type of the account. It cannot be changed after creation.
     */
    @NotNull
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
    @NotNull
    @IsoCurrency
    private String currency;
    @NotNull
    private AccountStatus status;
    /**
     * The initial balance of the account. This is the balance of the account at the time of
     * creation. It can be zero or any other value. If not provided, the initial balance is zero.
     */
    private BigDecimal initialBalance;
    /**
     * Institution to which the account belongs.
     */
    private UUID institutionId;
    /**
     * Details of a {@link AccountType#CREDIT_CARD} account. Must be empty for other types.
     */
    @Valid
    private CreditCardDetailsDTO creditCard;
    /**
     * Details of a {@link AccountType#LOAN} account. Must be empty for other types.
     */
    @Valid
    private LoanDetailsDTO loan;
    /**
     * Details of a {@link AccountType#PROPERTY} account. Must be empty for other types.
     */
    @Valid
    private PropertyDetailsDTO property;
    /**
     * Details of a {@link AccountType#VEHICLE} account. Must be empty for other types.
     */
    @Valid
    private VehicleDetailsDTO vehicle;
    /**
     * User who is creating the account.
     */
    @NotNull
    private String creator;
    /**
     * The organization that should own the account, one the current person is actively employed
     * by; missing for the current person.
     */
    private UUID organizationId;
    /**
     * Visibility of the account; {@link Visibility#PRIVATE} if missing.
     */
    private Visibility visibility;
    /**
     * Owner of the account, set by the orchestrator from {@link #organizationId}; values sent by
     * clients are replaced.
     */
    private PrincipalType ownerType;
    private UUID ownerId;
    /**
     * The initial ACL entries, set by the orchestrator; values sent by clients are replaced.
     */
    private List<GrantDTO> entries = new ArrayList<>();
}
