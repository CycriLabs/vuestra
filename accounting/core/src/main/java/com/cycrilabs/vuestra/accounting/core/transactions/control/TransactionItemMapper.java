package com.cycrilabs.vuestra.accounting.core.transactions.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionItemDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionItemDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionItemDTO;
import com.cycrilabs.vuestra.accounting.core.categories.control.CategoryMapper;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.TransactionItem;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        uses = { CategoryMapper.class })
public interface TransactionItemMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "transaction" })
    TransactionItemDTO toDTO(final TransactionItem entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "transaction", ignore = true),
            @Mapping(target = "category", source = "categoryId"),
    })
    TransactionItem fromDTO(final CreateTransactionItemDTO dto);

    @BeanMapping(ignoreUnmappedSourceProperties = { "id" })
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "transaction", ignore = true),
            @Mapping(target = "category", source = "categoryId"),
    })
    TransactionItem fromDTO(final UpdateTransactionItemDTO item);

    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
            ignoreUnmappedSourceProperties = "id")
    @Mappings(value = {
            @Mapping(source = "description", target = "description"),
            @Mapping(source = "categoryId", target = "category"),
            @Mapping(source = "amount", target = "amount"),
    })
    void patchDTO(final UpdateTransactionItemDTO dto, @MappingTarget final TransactionItem entity);

}
