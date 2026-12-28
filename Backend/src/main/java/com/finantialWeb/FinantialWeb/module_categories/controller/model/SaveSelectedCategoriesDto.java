package com.finantialWeb.FinantialWeb.module_categories.controller.model;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SaveSelectedCategoriesDto {

    @NotNull
    private List<@NotNull @Positive Long> categoryIds;
}
