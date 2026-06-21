package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DeleteCategoryDTO {
    private UUID category;
    private UUID newCategory;
}
