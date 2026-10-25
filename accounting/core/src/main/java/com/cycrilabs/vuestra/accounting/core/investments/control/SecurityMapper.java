package com.cycrilabs.vuestra.accounting.core.investments.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.investments.entity.SecurityPrice;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface SecurityMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "priceSyncLastAttemptAt",
            "priceSyncLastSuccessAt", "priceSyncLastError" })
    @Mapping(target = "latestPrice", ignore = true)
    @Mapping(target = "latestPriceDate", ignore = true)
    @Mapping(target = "latestPriceTime", ignore = true)
    @Mapping(target = "latestPriceSource", ignore = true)
    @Mapping(target = "hasIcon", ignore = true)
    SecurityDTO toDTO(final Security entity);

    /**
     * Maps the security with its latest price; the price is {@code null} if none is known.
     */
    default SecurityDTO toDTO(final Security entity, final SecurityPrice latestPrice) {
        final SecurityDTO dto = toDTO(entity);
        patchLatestPrice(latestPrice, dto);
        return dto;
    }

    @BeanMapping(ignoreByDefault = true, ignoreUnmappedSourceProperties = { "id", "security",
            "currency", "creator", "created", "updated" })
    @Mapping(source = "price", target = "latestPrice")
    @Mapping(source = "date", target = "latestPriceDate")
    @Mapping(source = "priceTime", target = "latestPriceTime")
    @Mapping(source = "source", target = "latestPriceSource")
    void patchLatestPrice(final SecurityPrice price, @MappingTarget final SecurityDTO dto);

    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "creator", "created", "updated" })
    @Mapping(source = "security.id", target = "securityId")
    SecurityPriceDTO toDTO(final SecurityPrice entity);
}
