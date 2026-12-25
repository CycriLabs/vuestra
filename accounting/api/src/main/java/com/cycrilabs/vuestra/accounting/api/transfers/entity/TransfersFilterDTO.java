package com.cycrilabs.vuestra.accounting.api.transfers.entity;

import java.util.Set;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class TransfersFilterDTO extends PageRequestDTO {
    private Set<TransferStatus> status;
    /**
     * Only the transfer the transaction belongs to, as outflow or inflow.
     */
    private UUID transactionId;
}
