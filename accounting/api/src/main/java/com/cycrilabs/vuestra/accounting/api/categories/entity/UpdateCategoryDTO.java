package com.cycrilabs.vuestra.accounting.api.categories.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.categories.control.ValidIcon;
import com.cycrilabs.vuestra.validation.constraints.HexCode;

@Getter
@Setter
@NoArgsConstructor
public class UpdateCategoryDTO {
    private String name;
    @HexCode
    private String color;
    @ValidIcon
    private String icon;
    /**
     * Whether the category groups income or expenses. Can only be changed on root categories;
     * their subcategories are changed accordingly.
     */
    private CategoryClassification classification;
}
