package com.finantialWeb.FinantialWeb.module_dashboard.controller.model;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardImportsDto {

    @NotNull
    private List<@NotNull Long> importIds;
}