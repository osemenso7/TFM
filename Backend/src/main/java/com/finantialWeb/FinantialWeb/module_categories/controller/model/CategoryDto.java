package com.finantialWeb.FinantialWeb.module_categories.controller.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.finantialWeb.FinantialWeb.module_categories.data.model.Category;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryDto {

    private Long id;
    private String name;

    @JsonProperty("isGlobal")
    private boolean isGlobal;

    @JsonProperty("isGlobal")
    public boolean isGlobal() {
        return isGlobal;
    }

    public static CategoryDto from(Category category) {
        return CategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .isGlobal(category.isGlobal())
                .build();
    }
}
