package com.finantialWeb.FinantialWeb.module_imports.controller.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateTransactionCategoryDto {

    @NotNull
    private Long categoryId;
}