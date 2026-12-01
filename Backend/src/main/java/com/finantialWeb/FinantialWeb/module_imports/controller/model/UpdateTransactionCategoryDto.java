package com.finantialWeb.FinantialWeb.module_imports.controller.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateTransactionCategoryDto {

    @NotNull
    @Positive
    private Long categoryId;
}