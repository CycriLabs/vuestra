package com.cycrilabs.vuestra.accounting.api.accounts.entity;

import java.util.UUID;

import jakarta.validation.Valid;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.validation.constraints.IsoCurrency;

@Getter
@Setter
@NoArgsConstructor
public class UpdateAccountDTO {
    /**
     * Each account can have a name that is freely chosen by the user.
     */
    private String name;
    /**
     * The description of the account can be used to store additional information.
     */
    private String description;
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
    @IsoCurrency
    private String currency;
    private AccountStatus status;
    /**
     * Institution to which the account belongs.
     */
    private UUID institutionId;
    /**
     * Details of a {@link AccountType#CREDIT_CARD} account. Must be empty for other types; given fields are merged into the existing details.
     */
    @Valid
    private CreditCardDetailsDTO creditCard;
    /**
     * Details of a {@link AccountType#LOAN} account. Must be empty for other types; given fields are merged into the existing details.
     */
    @Valid
    private LoanDetailsDTO loan;
    /**
     * Details of a {@link AccountType#PROPERTY} account. Must be empty for other types; given fields are merged into the existing details.
     */
    @Valid
    private PropertyDetailsDTO property;
    /**
     * Details of a {@link AccountType#VEHICLE} account. Must be empty for other types; given fields are merged into the existing details.
     */
    @Valid
    private VehicleDetailsDTO vehicle;
}
