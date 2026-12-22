package com.cycrilabs.vuestra.accounting.core.accounts.control;

import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreditCardDetailsDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.LoanDetailsDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.PropertyDetailsDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.UpdateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.VehicleDetailsDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.AccountDetails;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.CreditCardDetails;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.LoanDetails;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.PropertyDetails;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.VehicleDetails;
import com.cycrilabs.vuestra.accounting.core.balances.entity.CurrentBalance;
import com.cycrilabs.vuestra.accounting.core.institutions.control.InstitutionMapper;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        uses = { InstitutionMapper.class },
        injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface AccountMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "ownership", "aclEntries" })
    @Mappings(value = {
            @Mapping(target = "ownerType", source = "entity.ownership.ownerType"),
            @Mapping(target = "ownerId", source = "entity.ownership.ownerId"),
            @Mapping(target = "myPermission", ignore = true),
    })
    AccountDTO toDTO(final Account entity, final CurrentBalance current);

    @BeanMapping(ignoreUnmappedSourceProperties = { "initialBalance", "organizationId",
            "visibility", "ownerType", "ownerId", "entries" })
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "institution", source = "institutionId"),
            @Mapping(target = "ownership", ignore = true),
            @Mapping(target = "visibility", ignore = true),
            @Mapping(target = "aclEntries", ignore = true),
    })
    Account fromDTO(final CreateAccountDTO dto);

    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mappings(value = {
            @Mapping(source = "name", target = "name"),
            @Mapping(source = "description", target = "description"),
            @Mapping(source = "subtype", target = "subtype"),
            @Mapping(source = "assetClass", target = "assetClass"),
            @Mapping(source = "assetSubClass", target = "assetSubClass"),
            @Mapping(source = "currency", target = "currency"),
            @Mapping(source = "status", target = "status"),
            @Mapping(source = "institutionId", target = "institution"),
            @Mapping(source = "creditCard", target = "creditCard"),
            @Mapping(source = "loan", target = "loan"),
            @Mapping(source = "property", target = "property"),
            @Mapping(source = "vehicle", target = "vehicle"),
    })
    void patchDTO(final UpdateAccountDTO dto, @MappingTarget final Account entity);

    /**
     * Details share the primary key with their account, so the back reference has to be set
     * for newly created details.
     */
    @AfterMapping
    default void linkDetails(@MappingTarget final Account entity) {
        for (final AccountDetails details : new AccountDetails[] { entity.getCreditCard(),
                entity.getLoan(), entity.getProperty(), entity.getVehicle() }) {
            if (details != null) {
                details.setAccount(entity);
            }
        }
    }

    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "account" })
    CreditCardDetailsDTO toDTO(final CreditCardDetails entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "account" })
    LoanDetailsDTO toDTO(final LoanDetails entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "account" })
    PropertyDetailsDTO toDTO(final PropertyDetails entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "account" })
    VehicleDetailsDTO toDTO(final VehicleDetails entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "account", ignore = true)
    CreditCardDetails fromDTO(final CreditCardDetailsDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "account", ignore = true)
    LoanDetails fromDTO(final LoanDetailsDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "account", ignore = true)
    PropertyDetails fromDTO(final PropertyDetailsDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "account", ignore = true)
    VehicleDetails fromDTO(final VehicleDetailsDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "account", ignore = true)
    void patchDTO(final CreditCardDetailsDTO dto, @MappingTarget final CreditCardDetails entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "account", ignore = true)
    void patchDTO(final LoanDetailsDTO dto, @MappingTarget final LoanDetails entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "account", ignore = true)
    void patchDTO(final PropertyDetailsDTO dto, @MappingTarget final PropertyDetails entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "account", ignore = true)
    void patchDTO(final VehicleDetailsDTO dto, @MappingTarget final VehicleDetails entity);
}
