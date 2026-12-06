package com.finantialWeb.FinantialWeb.module_rules.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.finantialWeb.FinantialWeb.module_imports.data.model.Transaction;
import com.finantialWeb.FinantialWeb.module_rules.data.model.Rule;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleCondition;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.RuleOperator;

@Component
public class RuleEngine {

    public Optional<Rule> findMatchingRule(Transaction transaction, List<Rule> rules, Map<Long, List<RuleCondition>> conditionsByRuleId) {

        return rules.stream().filter(rule -> Boolean.TRUE.equals(rule.getEnabled()))
                                .filter(rule -> matchesRule(transaction, rule, conditionsByRuleId.getOrDefault(rule.getId(), List.of())))
                                .findFirst();
    }

    public boolean matchesRule(Transaction transaction, Rule rule, List<RuleCondition> conditions) {
        if (conditions.isEmpty()) {
            return false;
        }

        return switch (rule.getMatchType()) {
            case AND -> conditions.stream().allMatch(condition -> matchesCondition(transaction, condition));
            case OR -> conditions.stream().anyMatch(condition -> matchesCondition(transaction, condition));
            default -> false;
        };
    }

    public boolean matchesCondition(Transaction transaction, RuleCondition condition) {

        return switch (condition.getField()) {
            case CONCEPT -> matchesConcept(transaction.getConcept(), condition);
            case AMOUNT -> matchesAmount(transaction.getAmount(), condition);
            case DATE -> matchesDate(transaction.getDate(), condition);
            default -> false;
        };
    }

    private boolean matchesConcept(String concept, RuleCondition condition) {
        String normalizedConcept = concept.toLowerCase(Locale.ROOT);
        String normalizedValue = condition.getValue().toLowerCase(Locale.ROOT);
        RuleOperator operator = condition.getOperator();

        return switch (operator) {
            case CONTAINS -> normalizedConcept.contains(normalizedValue);
            case NOT_CONTAINS -> !normalizedConcept.contains(normalizedValue);
            case EQUALS -> normalizedConcept.equals(normalizedValue);
            case NOT_EQUALS -> !normalizedConcept.equals(normalizedValue);
            case STARTS_WITH -> normalizedConcept.startsWith(normalizedValue);
            case ENDS_WITH -> normalizedConcept.endsWith(normalizedValue);
            default -> false;
        };
    }

    private boolean matchesAmount(BigDecimal amount, RuleCondition condition) {
        BigDecimal value = new BigDecimal(condition.getValue());
        RuleOperator operator = condition.getOperator();

        int comparison = amount.compareTo(value);

        return switch (operator) {
            case EQUALS -> comparison == 0;
            case NOT_EQUALS -> comparison != 0;
            case GREATER_THAN -> comparison > 0;
            case LESS_THAN -> comparison < 0;
            case GREATER_OR_EQUAL -> comparison >= 0;
            case LESS_OR_EQUAL -> comparison <= 0;
            default -> false;
        };
    }

    private boolean matchesDate(LocalDate date, RuleCondition condition) {
        LocalDate value = LocalDate.parse(condition.getValue());
        RuleOperator operator = condition.getOperator();

        return switch (operator) {
            case EQUALS -> date.equals(value);
            case NOT_EQUALS -> !date.equals(value);
            case BEFORE -> date.isBefore(value);
            case AFTER -> date.isAfter(value);
            case BEFORE_OR_EQUAL -> !date.isAfter(value);
            case AFTER_OR_EQUAL -> !date.isBefore(value);
            default -> false;
        };
    }
}