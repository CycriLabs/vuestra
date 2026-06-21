package com.cycrilabs.vuestra.accounting.client.rest.transactions.entity;

import java.time.LocalDateTime;
import java.util.Set;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class TransactionsFilterParamDTO extends ListRequestParamDTO {
    @QueryParam("description")
    private String description;
    @QueryParam("startDate")
    private LocalDateTime startDate;
    @QueryParam("endDate")
    private LocalDateTime endDate;
    @QueryParam("status")
    private Set<TransactionStatus> status;
    @QueryParam("category")
    private Set<String> category;
}
