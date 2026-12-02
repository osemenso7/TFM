package com.finantialWeb.FinantialWeb.module_rules.controller.model;

import java.util.List;

import com.finantialWeb.FinantialWeb.module_rules.data.model.Rule;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleCondition;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.MatchType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RuleResponseDto {

    private Long id;
    private Long categoryId;
    private MatchType matchType;
    private Integer priority;
    private Boolean enabled;
    private List<RuleConditionResponseDto> conditions;

    public static RuleResponseDto from(Rule rule, List<RuleCondition> conditions) {
        return RuleResponseDto.builder()
                .id(rule.getId())
                .categoryId(rule.getCategory().getId())
                .matchType(rule.getMatchType())
                .priority(rule.getPriority())
                .enabled(rule.getEnabled())
                .conditions(conditions.stream()
                        .map(RuleConditionResponseDto::from)
                        .toList())
                .build();
    }
}