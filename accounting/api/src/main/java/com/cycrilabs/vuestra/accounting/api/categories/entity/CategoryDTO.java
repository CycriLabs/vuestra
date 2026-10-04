package com.cycrilabs.vuestra.accounting.api.categories.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class CategoryDTO extends BaseDTO {
    private UUID id;
    private String name;
    private String color;
    private String icon;
    /**
     * Whether the category groups income or expenses.
     */
    private CategoryClassification classification;
    /**
     * Parent category of a subcategory; {@code null} for root categories. Categories have at
     * most two levels.
     */
    private UUID parentId;
}
