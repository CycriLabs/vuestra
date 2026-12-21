package com.cycrilabs.vuestra.accounting.core.investments.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.UpdateSecurityDTO;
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

    /**
     * Maps the security with its latest price and whether it has an icon; see
     * {@link SecurityDTO#getHasIcon()}.
     */
    default SecurityDTO toDTO(final Security entity, final SecurityPrice latestPrice,
            final Boolean hasIcon) {
        final SecurityDTO dto = toDTO(entity, latestPrice);
        dto.setHasIcon(hasIcon);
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

    /**
     * Maps a new security; the service sets the normalized ticker. An empty ISIN is stored as
     * {@code null}.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "creator", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "updated", ignore = true)
    @Mapping(target = "ticker", ignore = true)
    @Mapping(target = "priceSyncLastAttemptAt", ignore = true)
    @Mapping(target = "priceSyncLastSuccessAt", ignore = true)
    @Mapping(target = "priceSyncLastError", ignore = true)
    @Mapping(source = "isin", target = "isin", qualifiedByName = "emptyToNull")
    @BeanMapping(ignoreUnmappedSourceProperties = { "ticker" })
    Security fromDTO(final CreateSecurityDTO dto);

    /**
     * Applies a partial update; fields left {@code null} are kept, an empty ISIN removes the
     * ISIN.
     */
    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(source = "name", target = "name")
    @Mapping(source = "countryCode", target = "countryCode")
    @Mapping(source = "isin", target = "isin", qualifiedByName = "emptyToNull")
    @Mapping(source = "assetClass", target = "assetClass")
    @Mapping(source = "assetSubClass", target = "assetSubClass")
    void patchEntity(final UpdateSecurityDTO dto, @MappingTarget final Security entity);

    @Named("emptyToNull")
    default String emptyToNull(final String value) {
        return value == null || value.isEmpty() ? null : value;
    }
}
