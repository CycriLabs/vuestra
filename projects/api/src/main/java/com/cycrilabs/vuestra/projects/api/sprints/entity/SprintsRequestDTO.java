package com.cycrilabs.vuestra.projects.api.sprints.entity;

import java.util.Set;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class SprintsRequestDTO extends PageRequestDTO {
    /**
     * Filter by sprint states. If specified, only sprints in one of the specified states will be
     * returned.
     */
    private Set<SprintState> states;
}
