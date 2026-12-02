package com.finantialWeb.FinantialWeb.module_rules.utils.exceptions;

public class ExceptionsRules {

    private ExceptionsRules() {
        // Prevent class instantiation
    }

    public static final String INVALID_RULE = "Invalid rule";
    public static final String RULE_NOT_FOUND = "Rule not found";
    public static final String CONDITIONS_REQUIRED = "At least one condition is required";
    public static final String INVALID_CONDITION = "Invalid condition";
    public static final String INVALID_OPERATOR = "Invalid operator for the specified field";
    public static final String INVALID_AMOUNT = "Invalid amount";
    public static final String INVALID_DATE = "Invalid date";
    public static final String INVALID_RULE_ORDER = "Invalid rule order";
}