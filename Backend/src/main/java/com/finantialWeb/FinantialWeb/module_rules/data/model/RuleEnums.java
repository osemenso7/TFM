package com.finantialWeb.FinantialWeb.module_rules.data.model;

import java.util.Set;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

public class RuleEnums {

    private RuleEnums() {
        // Prevent class instantiation.
    }

    public enum MatchType {
        AND,
        OR
    }

    @Getter
    @RequiredArgsConstructor
    public enum RuleField {

        CONCEPT(Set.of(
                RuleOperator.CONTAINS,
                RuleOperator.NOT_CONTAINS,
                RuleOperator.EQUALS,
                RuleOperator.NOT_EQUALS,
                RuleOperator.STARTS_WITH,
                RuleOperator.ENDS_WITH
        )),

        AMOUNT(Set.of(
                RuleOperator.EQUALS,
                RuleOperator.NOT_EQUALS,
                RuleOperator.GREATER_THAN,
                RuleOperator.LESS_THAN,
                RuleOperator.GREATER_OR_EQUAL,
                RuleOperator.LESS_OR_EQUAL
        )),

        DATE(Set.of(
                RuleOperator.EQUALS,
                RuleOperator.NOT_EQUALS,
                RuleOperator.BEFORE,
                RuleOperator.AFTER,
                RuleOperator.BEFORE_OR_EQUAL,
                RuleOperator.AFTER_OR_EQUAL
        ));

        private final Set<RuleOperator> validOperators;

        public boolean isValidOperator(RuleOperator operator) {
            return validOperators.contains(operator);
        }
    }

    public enum RuleOperator {
        EQUALS,
        NOT_EQUALS,
        CONTAINS,
        NOT_CONTAINS,
        STARTS_WITH,
        ENDS_WITH,
        GREATER_THAN,
        LESS_THAN,
        GREATER_OR_EQUAL,
        LESS_OR_EQUAL,
        BEFORE,
        AFTER,
        BEFORE_OR_EQUAL,
        AFTER_OR_EQUAL
    }
}
