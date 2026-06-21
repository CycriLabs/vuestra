package com.cycrilabs.vuestra.api.composition.api.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.shared.entity.DataFilterParamDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccountBalancesQueryResource {
    @GET
    ListDTO<DataPointDTO> read(@PathParam("accountId") final UUID accountId,
            @BeanParam @Valid final DataFilterParamDTO filterParams);
}
