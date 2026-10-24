package com.cycrilabs.vuestra.projects.client.rest.sprints.entity;

import java.util.Set;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintState;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class SprintsRequestParamDTO extends ListRequestParamDTO {
    /**
     * Filter by sprint states. If specified, only sprints in one of the specified states will be
     * returned.
     */
    @QueryParam("state")
    private Set<SprintState> states;
}
