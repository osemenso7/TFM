package com.finantialWeb.FinantialWeb.module_rules.controller.model;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RuleEnabledRequestDto {

    @NotNull
    private List<@NotNull @Positive Long> ruleIds;
}