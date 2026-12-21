package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.math.BigDecimal;
import java.util.UUID;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateTradeDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.PositionDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Trade;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface TradeMapper {
    /**
     * Maps a trade; quantity and value are returned positive, the type tells the direction.
     * The account id is given because it is not loaded yet for a new trade.
     */
    @BeanMapping(ignoreUnmappedSourceProperties = { "account", "accountId", "issueDate", "time",
            "excluded", "status", "externalId", "importId", "lockedAttributes", "dividend" })
    @Mapping(source = "accountId", target = "accountId")
    @Mapping(source = "hasIcon", target = "hasIcon")
    @Mapping(source = "entity.security.id", target = "securityId")
    @Mapping(source = "entity.security.ticker", target = "ticker")
    @Mapping(source = "entity.security.isin", target = "isin")
    @Mapping(source = "entity.qty", target = "qty", qualifiedByName = "abs")
    @Mapping(source = "entity.value", target = "value", qualifiedByName = "abs")
    TradeDTO toDTO(final Trade entity, final UUID accountId, final Boolean hasIcon);

    /**
     * Maps the fields of a new trade that are taken over as given; the service sets the
     * calculated ones.
     */
    @BeanMapping(ignoreByDefault = true,
            ignoreUnmappedSourceProperties = { "securityId", "qty", "fee", "tagIds" })
    @Mapping(source = "type", target = "type")
    @Mapping(source = "date", target = "date")
    @Mapping(source = "price", target = "price")
    @Mapping(source = "notes", target = "notes")
    Trade fromDTO(final CreateTradeDTO dto);

    /**
     * Maps the security of a position; the service sets the calculated values.
     */
    @BeanMapping(ignoreByDefault = true,
            ignoreUnmappedSourceProperties = { "exchangeOperatingMic", "countryCode", "currency",
                    "priceSyncLastAttemptAt", "priceSyncLastSuccessAt", "priceSyncLastError",
                    "creator", "created", "updated" })
    @Mapping(source = "security.id", target = "securityId")
    @Mapping(source = "security.ticker", target = "ticker")
    @Mapping(source = "security.name", target = "name")
    @Mapping(source = "security.isin", target = "isin")
    @Mapping(source = "security.assetClass", target = "assetClass")
    @Mapping(source = "security.assetSubClass", target = "assetSubClass")
    @Mapping(source = "hasIcon", target = "hasIcon")
    PositionDTO toPosition(final Security security, final Boolean hasIcon);

    @Named("abs")
    default BigDecimal abs(final BigDecimal value) {
        return value == null ? null : value.abs();
    }
}
