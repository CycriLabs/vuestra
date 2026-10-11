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
    @BeanMapping(ignoreUnmappedSourceProperties = { "account", "date", "time", "externalId",
            "importId" })
    @Mapping(target = "description", source = "name")
    TransactionDTO toDTO(final Transaction entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "account", ignore = true),
            @Mapping(target = "accountId", ignore = true),
            @Mapping(target = "merchant", ignore = true),
            @Mapping(target = "category", source = "categoryId"),
            @Mapping(target = "name", source = "description"),
            // issueDate sets both, date and time
            @Mapping(target = "date", ignore = true),
            @Mapping(target = "time", ignore = true),
            // the currency is the one of the account and set when persisting
            @Mapping(target = "currency", ignore = true),
            @Mapping(target = "externalId", ignore = true),
            @Mapping(target = "importId", ignore = true),
            @Mapping(target = "lockedAttributes", ignore = true),
    })
    Transaction fromDTO(final CreateTransactionDTO dto);

    @BeanMapping(ignoreUnmappedSourceProperties = { "fromAccountId", "toAccountId", "toAmount",
            "notes" })
    @Mappings(value = {
            @Mapping(target = "kind", ignore = true),
            @Mapping(target = "items", ignore = true),
            @Mapping(target = "status", ignore = true),
            @Mapping(target = "notes", ignore = true),
            @Mapping(target = "excluded", ignore = true),
    })
    CreateTransactionDTO convertDTO(final TransferTransactionDTO transferTransaction);

    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
            ignoreUnmappedSourceProperties = { "items", "clearCategory", "clearMerchant" }
    )
    @Mappings(value = {
            @Mapping(target = "status", source = "status"),
            @Mapping(target = "kind", source = "kind"),
            @Mapping(target = "category", source = "categoryId"),
            @Mapping(target = "merchant", source = "merchantId"),
            @Mapping(target = "notes", source = "notes"),
            @Mapping(target = "excluded", source = "excluded"),
    })
    void patchDTO(final UpdateTransactionDTO dto, @MappingTarget final Transaction entity);
}
