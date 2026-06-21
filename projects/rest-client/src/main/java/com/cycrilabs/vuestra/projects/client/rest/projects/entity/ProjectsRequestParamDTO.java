package com.cycrilabs.vuestra.projects.client.rest.projects.entity;

import java.util.Set;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class ProjectsRequestParamDTO extends ListRequestParamDTO {
    @QueryParam("title")
    private String title;

    @QueryParam("state")
    private Set<String> states;

    @QueryParam("type")
    private Set<String> types;
}
