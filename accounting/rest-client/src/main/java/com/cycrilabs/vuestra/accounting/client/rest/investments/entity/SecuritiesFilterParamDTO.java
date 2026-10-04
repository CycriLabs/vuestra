package com.cycrilabs.vuestra.accounting.client.rest.investments.entity;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SecuritiesFilterParamDTO {
    /**
     * Text contained in the ticker or name of the security.
     */
    @QueryParam("search")
    private String search;
}
