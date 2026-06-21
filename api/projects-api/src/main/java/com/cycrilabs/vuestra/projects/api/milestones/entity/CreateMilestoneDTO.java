package com.cycrilabs.vuestra.projects.api.milestones.entity;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateMilestoneDTO {
    @NotBlank
    private String version;
    private String description;
    private LocalDate startDate;
    private LocalDate dueDate;
    @NotNull
    private String creator;
}

