package com.cycrilabs.vuestra.projects.api.projects.entity;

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
public class ProjectsRequestDTO extends PageRequestDTO {
    private String title;
    private Set<String> states;
    private Set<String> types;
}
