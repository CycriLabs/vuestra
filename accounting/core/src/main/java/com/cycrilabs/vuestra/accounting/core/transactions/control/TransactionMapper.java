package com.cycrilabs.vuestra.accounting.core.transactions.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransferTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionDTO;
import com.cycrilabs.vuestra.accounting.core.categories.control.CategoryMapper;
import com.cycrilabs.vuestra.accounting.core.merchants.control.MerchantMapper;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        uses = { TransactionItemMapper.class, CategoryMapper.class, MerchantMapper.class })
public interface TransactionMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "account" })
    TransactionDTO toDTO(final Transaction entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "account", ignore = true),
            @Mapping(target = "accountId", ignore = true),
            @Mapping(target = "merchant", ignore = true),
            @Mapping(target = "category", source = "categoryId"),
    })
    Transaction fromDTO(final CreateTransactionDTO dto);

    @BeanMapping(ignoreUnmappedSourceProperties = { "fromAccountId", "toAccountId" })
    @Mappings(value = {
            @Mapping(target = "type", ignore = true),
            @Mapping(target = "items", ignore = true),
            @Mapping(target = "status", ignore = true),
    })
    CreateTransactionDTO convertDTO(final TransferTransactionDTO transferTransaction);

    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
            ignoreUnmappedSourceProperties = { "items" }
    )
    @Mappings(value = {
            @Mapping(target = "status", source = "status"),
            @Mapping(target = "category", source = "categoryId"),
            @Mapping(target = "merchant", source = "merchantId"),
    })
    void patchDTO(final UpdateTransactionDTO dto, @MappingTarget final Transaction entity);
}
