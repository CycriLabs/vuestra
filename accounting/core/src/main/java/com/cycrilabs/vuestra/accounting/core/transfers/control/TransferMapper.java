package com.cycrilabs.vuestra.accounting.core.transfers.control;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.accounting.core.transactions.control.TransactionMapper;
import com.cycrilabs.vuestra.accounting.core.transfers.entity.Transfer;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        uses = { TransactionMapper.class })
public interface TransferMapper {
    TransferDTO toDTO(final Transfer entity);
}
