package com.cycrilabs.vuestra.projects.api.milestones.entity;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
public class MilestoneDTO extends BaseDTO {
    private String id;
    private String version;
    private String description;
    private LocalDate startDate;
    private LocalDate dueDate;
    private boolean closed;
}

