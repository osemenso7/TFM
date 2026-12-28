package com.finantialWeb.FinantialWeb.module_dashboard.controller.model;

import java.util.List;

import com.finantialWeb.FinantialWeb.module_dashboard.utils.Consts;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardImportsDto {

    @NotNull
    @Size(max = Consts.MAX_SELECTED_IMPORTS)
    private List<@NotNull Long> importIds;
}