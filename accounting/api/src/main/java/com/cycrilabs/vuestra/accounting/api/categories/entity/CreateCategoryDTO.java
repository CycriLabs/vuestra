package com.cycrilabs.vuestra.accounting.api.categories.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.categories.control.ValidIcon;
import com.cycrilabs.vuestra.validation.constraints.HexCode;

@Getter
@Setter
@NoArgsConstructor
public class CreateCategoryDTO {
    @NotBlank
    private String name;
    @NotBlank
    @HexCode
    private String color;
    @NotNull
    @ValidIcon
    private String icon;
    /**
     * Whether the category groups income or expenses. Subcategories inherit the classification
     * of their parent; root categories default to {@link CategoryClassification#EXPENSE}.
     */
    private CategoryClassification classification;
    /**
     * Parent category to create a subcategory. The parent must be a root category.
     */
    private UUID parentId;
    @NotNull
    private String creator;
}
