package com.finantialWeb.FinantialWeb.module_categories.controller.model;

import com.finantialWeb.FinantialWeb.module_categories.utils.Consts;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateCategoryDto {

    @NotBlank
    @Size(max = Consts.MAX_CATEGORY_NAME_LENGTH)
    private String name;
}