package com.finantialWeb.FinantialWeb.module_rules.service.model;

import java.util.List;
import java.util.Map;

import com.finantialWeb.FinantialWeb.module_rules.data.model.Rule;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleCondition;

public record RuleSet(List<Rule> rules, Map<Long, List<RuleCondition>> conditionsByRuleId) {
}