package com.cycrilabs.vuestra.accounting.client.rest.transfers.entity;

import java.util.Set;
import java.util.UUID;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferStatus;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class TransfersFilterParamDTO extends ListRequestParamDTO {
    @QueryParam("status")
    private Set<TransferStatus> status;
    /**
     * Only the transfer the transaction belongs to; an empty list if there is none.
     */
    @QueryParam("transactionId")
    private UUID transactionId;
}
