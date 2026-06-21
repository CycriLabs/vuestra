package com.cycrilabs.vuestra.accounting.core.accounts.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.UpdateAccountDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.institutions.control.InstitutionMapper;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        uses = { InstitutionMapper.class })
public interface AccountMapper {
    AccountDTO toDTO(final Account entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "initialBalance" })
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "institution", source = "institutionId"),
    })
    Account fromDTO(final CreateAccountDTO dto);

    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mappings(value = {
            @Mapping(source = "name", target = "name"),
            @Mapping(source = "description", target = "description"),
            @Mapping(source = "currency", target = "currency"),
            @Mapping(source = "status", target = "status"),
            @Mapping(source = "institutionId", target = "institution"),
    })
    void patchDTO(final UpdateAccountDTO dto, @MappingTarget final Account entity);
}
