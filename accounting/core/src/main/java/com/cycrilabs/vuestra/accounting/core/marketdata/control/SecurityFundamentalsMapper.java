package com.cycrilabs.vuestra.accounting.core.marketdata.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.core.marketdata.entity.SecurityFundamentals;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface SecurityFundamentalsMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "security", "creator", "created",
            "updated" })
    @Mapping(source = "security.id", target = "securityId")
    SecurityFundamentalsDTO toDTO(final SecurityFundamentals entity);

    /**
     * Replaces the figures of the stored snapshot by those of a newer one; the security is kept.
     */
    @BeanMapping(ignoreUnmappedSourceProperties = "securityId")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "security", ignore = true)
    @Mapping(target = "creator", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "updated", ignore = true)
    void patchEntity(final SecurityFundamentalsDTO dto,
            @MappingTarget final SecurityFundamentals entity);
}
