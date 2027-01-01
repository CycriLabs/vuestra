package com.cycrilabs.vuestra.projects.api.milestones.entity;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateMilestoneDTO {
    private String version;
    private String description;
    private LocalDate startDate;
    private LocalDate dueDate;
    /**
     * Whether the milestone is closed; {@code null} keeps the setting.
     */
    private Boolean closed;
}

