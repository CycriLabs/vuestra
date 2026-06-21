package com.cycrilabs.vuestra.accounting.api.categories.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DeleteCategoryDTO {
    /**
     * The ID of the category that will be used to replace the deleted category. If nothing is
     * provided, the category will be deleted without replacement.
     */
    private UUID newCategory;
}
