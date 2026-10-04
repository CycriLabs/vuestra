package com.cycrilabs.vuestra.accounting.core.accounts.control;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountType;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.InvalidAccountException;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.UpdateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.boundary.InstitutionsService;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountValidator {
    private final InstitutionsService institutionsController;
    private final AccountStatusTransitionValidator statusTransitionValidator;

    /**
     * Validates the account data.
     *
     * @param payload the account data to validate
     * @throws InvalidAccountException if the data violates a domain rule
     */
    public void validate(final CreateAccountDTO payload) {
        validateInstitutionExist(payload.getInstitutionId());
        validateDetailsMatchType(payload.getType(), detailTypes(payload.getCreditCard() != null,
                payload.getLoan() != null, payload.getProperty() != null,
                payload.getVehicle() != null));
        validateAssetClass(payload.getType(), payload.getAssetClass(),
                payload.getAssetSubClass());
    }

    /**
     * Validates the account data. This method is used when updating an account.
     *
     * @param payload the account data to validate
     * @param entity the existing account entity
     * @throws InvalidAccountException if the data violates a domain rule
     */
    public void validate(final UpdateAccountDTO payload, final Account entity) {
        validateInstitutionExist(payload.getInstitutionId());
        validateDetailsMatchType(entity.getType(), detailTypes(payload.getCreditCard() != null,
                payload.getLoan() != null, payload.getProperty() != null,
                payload.getVehicle() != null));
        validateAssetClass(entity.getType(), payload.getAssetClass(),
                payload.getAssetSubClass());
        statusTransitionValidator.validateTransition(entity, payload.getStatus());
        validateCurrencyUnchanged(payload.getCurrency(), entity);
    }

    /**
     * Validates that the currency is not changed. Entries store the currency of their account,
     * and every account has at least its opening balance entry.
     *
     * @param currency the new currency
     * @param entity the existing account entity
     */
    static void validateCurrencyUnchanged(final String currency, final Account entity) {
        if (currency != null && !currency.equals(entity.getCurrency())) {
            throw new InvalidAccountException("The currency of an account cannot be changed");
        }
    }

    /**
     * Validates that asset classes are only given for asset accounts.
     *
     * @param type the account type
     * @param assetClass the asset class, may be {@code null}
     * @param assetSubClass the asset sub class, may be {@code null}
     */
    static void validateAssetClass(final AccountType type, final AssetClass assetClass,
            final AssetSubClass assetSubClass) {
        if ((assetClass != null || assetSubClass != null) && !type.isAsset()) {
            throw new InvalidAccountException(
                    "An asset class is only allowed for asset accounts, not for " + type);
        }
    }

    /**
     * Validates whether the given institution exists.
     *
     * @param institutionId the institution ID to validate
     */
    private void validateInstitutionExist(final UUID institutionId) {
        if (institutionId == null) {
            return;
        }

        try {
            institutionsController.read(institutionId);
        } catch (final DataNotFoundException e) {
            throw new InvalidAccountException("Institution does not exist");
        }
    }

    /**
     * Validates that only the details belonging to the account type are given.
     *
     * @param type the account type
     * @param detailTypes the account types for which details are given
     */
    static void validateDetailsMatchType(final AccountType type,
            final List<AccountType> detailTypes) {
        for (final AccountType detailType : detailTypes) {
            if (detailType != type) {
                throw new InvalidAccountException(
                        "Details for " + detailType + " are not allowed for an account of type "
                                + type);
            }
        }
    }

    private static List<AccountType> detailTypes(final boolean creditCard, final boolean loan,
            final boolean property, final boolean vehicle) {
        final List<AccountType> types = new ArrayList<>();
        if (creditCard) {
            types.add(AccountType.CREDIT_CARD);
        }
        if (loan) {
            types.add(AccountType.LOAN);
        }
        if (property) {
            types.add(AccountType.PROPERTY);
        }
        if (vehicle) {
            types.add(AccountType.VEHICLE);
        }
        return types;
    }
}
