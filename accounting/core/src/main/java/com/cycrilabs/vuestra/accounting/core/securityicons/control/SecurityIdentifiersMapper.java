package com.cycrilabs.vuestra.accounting.core.securityicons.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.ValueMapping;

import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.integrations.securityicons.api.entity.SecurityIdentifiers;
import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentType;

/**
 * Maps a security to the identifiers an icon provider resolves its icon by.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface SecurityIdentifiersMapper {
    @Mapping(target = "type", source = "assetSubClass")
    SecurityIdentifiers toIdentifiers(final Security security);

    /**
     * The type of a security for providers; {@code null} for sub classes they do not know.
     */
    @ValueMapping(source = MappingConstants.ANY_REMAINING, target = MappingConstants.NULL)
    InstrumentType toInstrumentType(final AssetSubClass assetSubClass);
}
