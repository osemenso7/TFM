package com.finantialWeb.FinantialWeb;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.finantialWeb.FinantialWeb.module_imports.data.model.Transaction;
import com.finantialWeb.FinantialWeb.module_rules.data.model.Rule;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleCondition;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.MatchType;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.RuleField;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.RuleOperator;
import com.finantialWeb.FinantialWeb.module_rules.service.RuleEngine;

class RuleEngineTest {

    private final RuleEngine ruleEngine = new RuleEngine();

    @ParameterizedTest
    @CsvSource({
            "CONTAINS, mercadona, true",
            "CONTAINS, carrefour, false",
            "NOT_CONTAINS, carrefour, true",
            "NOT_CONTAINS, mercadona, false",
            "EQUALS, compra mercadona, true",
            "EQUALS, mercadona, false",
            "NOT_EQUALS, mercadona, true",
            "NOT_EQUALS, compra mercadona, false",
            "STARTS_WITH, compra, true",
            "STARTS_WITH, mercadona, false",
            "ENDS_WITH, mercadona, true",
            "ENDS_WITH, compra, false"
    })
    void matchesConcept(RuleOperator operator, String value, boolean expected) {
        Transaction transaction = Transaction.createTransaction(
                "COMPRA MERCADONA",
                LocalDate.of(2026, 12, 5),
                new BigDecimal("-45.50")
        );

        RuleCondition condition = RuleCondition.builder()
                .field(RuleField.CONCEPT)
                .operator(operator)
                .value(value)
                .build();

        assertEquals(expected, ruleEngine.matchesCondition(transaction, condition));
    }

    @ParameterizedTest
    @CsvSource({
            "EQUALS, -45.50, true",
            "EQUALS, -45.5, true",
            "EQUALS, -45.51, false",
            "NOT_EQUALS, -45.51, true",
            "NOT_EQUALS, -45.50, false",
            "GREATER_THAN, -50, true",
            "GREATER_THAN, -40, false",
            "GREATER_THAN, -45.50, false",
            "LESS_THAN, -40, true",
            "LESS_THAN, -50, false",
            "LESS_THAN, -45.50, false",
            "GREATER_OR_EQUAL, -50, true",
            "GREATER_OR_EQUAL, -45.50, true",
            "GREATER_OR_EQUAL, -40, false",
            "LESS_OR_EQUAL, -40, true",
            "LESS_OR_EQUAL, -45.50, true",
            "LESS_OR_EQUAL, -50, false",
            "LESS_THAN, 0, true",
            "GREATER_THAN, 0, false",
            "LESS_THAN, 45.50, true",
            "EQUALS, 45.50, false"
    })
    void matchesAmount(RuleOperator operator, String value, boolean expected) {

        Transaction transaction = Transaction.createTransaction(
                "COMPRA MERCADONA",
                LocalDate.of(2026, 12, 5),
                new BigDecimal("-45.50")
        );

        RuleCondition condition = RuleCondition.builder()
                .field(RuleField.AMOUNT)
                .operator(operator)
                .value(value)
                .build();

        assertEquals(expected, ruleEngine.matchesCondition(transaction, condition));
    }

    @ParameterizedTest
    @CsvSource({
            "EQUALS, 2026-12-05, true",
            "EQUALS, 2026-12-04, false",
            "NOT_EQUALS, 2026-12-04, true",
            "NOT_EQUALS, 2026-12-05, false",
            "BEFORE, 2026-12-06, true",
            "BEFORE, 2026-12-04, false",
            "BEFORE, 2026-12-05, false",
            "AFTER, 2026-12-04, true",
            "AFTER, 2026-12-06, false",
            "AFTER, 2026-12-05, false",
            "BEFORE_OR_EQUAL, 2026-12-06, true",
            "BEFORE_OR_EQUAL, 2026-12-05, true",
            "BEFORE_OR_EQUAL, 2026-12-04, false",
            "AFTER_OR_EQUAL, 2026-12-04, true",
            "AFTER_OR_EQUAL, 2026-12-05, true",
            "AFTER_OR_EQUAL, 2026-12-06, false"
    })
    void matchesDate(RuleOperator operator, String value, boolean expected) {

        Transaction transaction = Transaction.createTransaction(
                "COMPRA MERCADONA",
                LocalDate.of(2026, 12, 5),
                new BigDecimal("-45.50")
        );

        RuleCondition condition = RuleCondition.builder()
                .field(RuleField.DATE)
                .operator(operator)
                .value(value)
                .build();

        assertEquals(expected, ruleEngine.matchesCondition(transaction, condition));
    }

    @ParameterizedTest
    @CsvSource({
            "AND, mercadona, 0, true",
            "AND, mercadona, -50, false",
            "AND, carrefour, 0, false",
            "AND, carrefour, -50, false",
            "OR, mercadona, 0, true",
            "OR, mercadona, -50, true",
            "OR, carrefour, 0, true",
            "OR, carrefour, -50, false"
    })
    void matchesRule(MatchType matchType, String conceptValue, String amountValue, boolean expected) {
        Transaction transaction = Transaction.createTransaction(
                "COMPRA MERCADONA",
                LocalDate.of(2026, 12, 5),
                new BigDecimal("-45.50")
        );

        Rule rule = Rule.builder()
                .matchType(matchType)
                .build();

        RuleCondition conceptCondition = RuleCondition.builder()
                .field(RuleField.CONCEPT)
                .operator(RuleOperator.CONTAINS)
                .value(conceptValue)
                .build();

        RuleCondition amountCondition = RuleCondition.builder()
                .field(RuleField.AMOUNT)
                .operator(RuleOperator.LESS_THAN)
                .value(amountValue)
                .build();

        List<RuleCondition> conditions = List.of(conceptCondition, amountCondition);

        assertEquals(expected, ruleEngine.matchesRule(transaction, rule, conditions));
    }

    @ParameterizedTest
    @CsvSource({
            "AND",
            "OR"
    })
    void matchesRuleWithoutConditions(MatchType matchType) {
        Transaction transaction = Transaction.createTransaction(
                "COMPRA MERCADONA",
                LocalDate.of(2026, 12, 5),
                new BigDecimal("-45.50")
        );

        Rule rule = Rule.builder()
                .matchType(matchType)
                .build();

        assertEquals(false, ruleEngine.matchesRule(transaction, rule, List.of()));
    }

    @ParameterizedTest
    @CsvSource({
            "true, mercadona, true, compra, 1",
            "true, carrefour, true, compra, 2",
            "false, mercadona, true, compra, 2",
            "true, mercadona, false, compra, 1",
            "false, mercadona, false, compra, -1",
            "true, carrefour, true, lidl, -1",
            "false, mercadona, true, lidl, -1"
    })
    @SuppressWarnings("null")
    void findMatchingRule(boolean firstEnabled, String firstValue, boolean secondEnabled, String secondValue, Long expectedRuleId) {

        Transaction transaction = Transaction.createTransaction(
                "COMPRA MERCADONA",
                LocalDate.of(2026, 12, 5),
                new BigDecimal("-45.50")
        );

        Rule firstRule = Rule.builder()
                .id(1L)
                .priority(0)
                .matchType(MatchType.AND)
                .enabled(firstEnabled)
                .build();

        Rule secondRule = Rule.builder()
                .id(2L)
                .priority(1)
                .matchType(MatchType.AND)
                .enabled(secondEnabled)
                .build();

        RuleCondition firstCondition = RuleCondition.builder()
                .field(RuleField.CONCEPT)
                .operator(RuleOperator.CONTAINS)
                .value(firstValue)
                .build();

        RuleCondition secondCondition = RuleCondition.builder()
                .field(RuleField.CONCEPT)
                .operator(RuleOperator.CONTAINS)
                .value(secondValue)
                .build();

        List<Rule> rules = List.of(firstRule, secondRule);
        Map<Long, List<RuleCondition>> conditionsByRuleId = Map.of(firstRule.getId(), List.of(firstCondition), secondRule.getId(), List.of(secondCondition));
        Optional<Rule> result = ruleEngine.findMatchingRule(transaction, rules, conditionsByRuleId);

        assertEquals(expectedRuleId, result.map(Rule::getId).orElse(-1L));
    }

    @Test
    void findMatchingRuleWithoutRules() {

        Transaction transaction = Transaction.createTransaction(
                "COMPRA MERCADONA",
                LocalDate.of(2026, 12, 5),
                new BigDecimal("-45.50")
        );

        Optional<Rule> result = ruleEngine.findMatchingRule(transaction, List.of(), Map.of());

        assertEquals(Optional.empty(), result);
    }

    @Test
    void findMatchingRuleWithoutConditions() {

        Transaction transaction = Transaction.createTransaction(
                "COMPRA MERCADONA",
                LocalDate.of(2026, 12, 5),
                new BigDecimal("-45.50")
        );

        Rule rule = Rule.builder()
                .id(1L)
                .priority(0)
                .matchType(MatchType.AND)
                .enabled(true)
                .build();

        Optional<Rule> result = ruleEngine.findMatchingRule(transaction, List.of(rule), Map.of());

        assertEquals(Optional.empty(), result);
    }
}