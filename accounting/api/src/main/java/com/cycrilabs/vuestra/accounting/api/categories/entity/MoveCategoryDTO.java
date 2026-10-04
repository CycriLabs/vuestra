package com.cycrilabs.vuestra.accounting.api.categories.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MoveCategoryDTO {
    /**
     * The ID of the new parent, which must be a root category with the same classification. If
     * nothing is provided, the category becomes a root category.
     */
    private UUID parentId;
}
