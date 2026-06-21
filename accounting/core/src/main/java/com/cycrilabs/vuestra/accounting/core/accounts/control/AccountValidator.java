package com.cycrilabs.vuestra.accounting.core.accounts.control;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.UpdateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.boundary.InstitutionsService;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.InstitutionDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountValidator {
    private final InstitutionsService institutionsController;

    /**
     * Validates the account data.
     *
     * @param payload the account data to validate
     */
    public void validate(final CreateAccountDTO payload) {
        validateInstitutionExist(payload.getInstitutionId());
    }

    /**
     * Validates the account data. This method is used when updating an account.
     *
     * @param payload the account data to validate
     * @param entity the existing account entity
     */
    public void validate(final UpdateAccountDTO payload, final Account entity) {
        validateInstitutionExist(payload.getInstitutionId());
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
            final InstitutionDTO entity = institutionsController.read(institutionId);
        } catch (final DataNotFoundException e) {
            throw new BadRequestException("Transaction category does not exist");
        }
    }
}
