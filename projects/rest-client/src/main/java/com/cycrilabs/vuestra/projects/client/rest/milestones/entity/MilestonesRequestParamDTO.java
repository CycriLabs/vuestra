package com.cycrilabs.vuestra.projects.client.rest.milestones.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class MilestonesRequestParamDTO extends ListRequestParamDTO {
}
