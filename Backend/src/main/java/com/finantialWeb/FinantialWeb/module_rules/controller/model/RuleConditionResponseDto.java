package com.finantialWeb.FinantialWeb.module_rules.controller.model;

import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleCondition;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.RuleField;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.RuleOperator;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RuleConditionResponseDto {

    private Long id;
    private RuleField field;
    private RuleOperator operator;
    private String value;

    public static RuleConditionResponseDto from(RuleCondition condition) {
        return RuleConditionResponseDto.builder()
                .id(condition.getId())
                .field(condition.getField())
                .operator(condition.getOperator())
                .value(condition.getValue())
                .build();
    }
}