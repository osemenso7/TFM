package com.finantialWeb.FinantialWeb.module_rules.controller.model;

import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.RuleField;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.RuleOperator;
import com.finantialWeb.FinantialWeb.module_rules.utils.Consts;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RuleConditionRequestDto {

    @NotNull
    private RuleField field;

    @NotNull
    private RuleOperator operator;

    @NotBlank
    @Size(max = Consts.MAX_CONDITIONS)
    private String value;
}