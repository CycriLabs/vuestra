package com.cycrilabs.vuestra.accounting.core.merchants.control;

import java.util.UUID;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.accounting.api.merchants.entity.CreateMerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.MerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.UpdateMerchantDTO;
import com.cycrilabs.vuestra.accounting.core.merchants.entity.Merchant;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface MerchantMapper {
    MerchantDTO toDTO(final Merchant entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
    })
    Merchant fromDTO(final CreateMerchantDTO dto);

    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mappings(value = {
            @Mapping(source = "name", target = "name"),
            @Mapping(source = "color", target = "color"),
            @Mapping(source = "iconUrl", target = "iconUrl")
    })
    void patchDTO(final UpdateMerchantDTO dto, @MappingTarget final Merchant entity);

    default Merchant merchantIdToMerchant(final UUID merchantId) {
        if (merchantId == null) {
            return null;
        }

        final Merchant merchant = new Merchant();
        merchant.setId(merchantId);
        return merchant;
    }
}
