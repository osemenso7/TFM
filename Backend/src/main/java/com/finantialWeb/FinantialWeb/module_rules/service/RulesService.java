package com.finantialWeb.FinantialWeb.module_rules.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.finantialWeb.FinantialWeb.module_categories.data.CategoryJpaRepository;
import com.finantialWeb.FinantialWeb.module_categories.data.model.Category;
import com.finantialWeb.FinantialWeb.module_categories.utils.exceptions.ExceptionsCategories;
import com.finantialWeb.FinantialWeb.module_categories.utils.exceptions.InvalidCategoryException;
import com.finantialWeb.FinantialWeb.module_rules.controller.model.RuleConditionRequestDto;
import com.finantialWeb.FinantialWeb.module_rules.controller.model.RuleOrderRequestDto;
import com.finantialWeb.FinantialWeb.module_rules.controller.model.RuleRequestDto;
import com.finantialWeb.FinantialWeb.module_rules.controller.model.RuleResponseDto;
import com.finantialWeb.FinantialWeb.module_rules.data.RuleConditionJpaRepository;
import com.finantialWeb.FinantialWeb.module_rules.data.RuleJpaRepository;
import com.finantialWeb.FinantialWeb.module_rules.data.model.Rule;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleCondition;
import com.finantialWeb.FinantialWeb.module_rules.service.model.RuleSet;
import com.finantialWeb.FinantialWeb.module_rules.utils.Consts;
import com.finantialWeb.FinantialWeb.module_rules.utils.exceptions.ExceptionsRules;
import com.finantialWeb.FinantialWeb.module_rules.utils.exceptions.InvalidRuleException;
import com.finantialWeb.FinantialWeb.module_users.data.model.User;
import com.finantialWeb.FinantialWeb.module_users.service.UsersService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class RulesService {

    private final UsersService usersService;
    private final RuleJpaRepository ruleRepository;
    private final RuleConditionJpaRepository ruleConditionRepository;
    private final CategoryJpaRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<RuleResponseDto> getAllRules() {
        User user = usersService.getAuthenticatedUser();
        List<Rule> rules = ruleRepository.findByUser_IdOrderByPriorityAscIdAsc(user.getId());
        Map<Long, List<RuleCondition>> conditionsByRuleId = getConditionsByRuleId(rules);

        return rules.stream().map(rule -> RuleResponseDto.from(rule, conditionsByRuleId.getOrDefault(rule.getId(), List.of()))).toList();
    }

    @Transactional(readOnly = true)
    public RuleSet getEnabledRules() {
        User user = usersService.getAuthenticatedUser();
        List<Rule> rules = ruleRepository.findByUser_IdAndEnabledTrueOrderByPriorityAscIdAsc(user.getId());
        Map<Long, List<RuleCondition>> conditionsByRuleId = getConditionsByRuleId(rules);

        return new RuleSet(rules, conditionsByRuleId);
    }

    @SuppressWarnings("java:S1612")
    private Map<Long, List<RuleCondition>> getConditionsByRuleId(List<Rule> rules) {
        if (rules.isEmpty()) {
            return Map.of();
        }

        List<Long> ruleIds = rules.stream().map(rule -> rule.getId()).toList();
        List<RuleCondition> conditions = ruleConditionRepository.findByRule_IdInOrderByIdAsc(ruleIds);

        return conditions.stream().collect(Collectors.groupingBy(condition -> condition.getRule().getId()));
    }

    @Transactional
    public RuleResponseDto createRule(RuleRequestDto ruleRequestDto) {
        validateRuleRequest(ruleRequestDto);

        User user = usersService.getAuthenticatedUser();

        if (ruleRepository.countByUser_Id(user.getId()) >= Consts.MAX_RULES) {
            throw new InvalidRuleException(ExceptionsRules.INVALID_RULE);
        }

        Category category = getValidTargetCategory(ruleRequestDto.getCategoryId(), user.getId());

        Integer priority = ruleRepository.findFirstByUser_IdOrderByPriorityDescIdDesc(user.getId())
                                            .map(rule -> rule.getPriority() + 1)
                                            .orElse(0);

        Rule rule = Rule.builder()
                        .user(user)
                        .category(category)
                        .matchType(ruleRequestDto.getMatchType())
                        .priority(priority)
                        .build();

        Rule savedRule = ruleRepository.save(rule);
        List<RuleCondition> conditions = createConditions(savedRule, ruleRequestDto.getConditions());
        List<RuleCondition> savedConditions = ruleConditionRepository.saveAll(conditions);

        return RuleResponseDto.from(savedRule, savedConditions);
    }

    private List<RuleCondition> createConditions(Rule rule, List<RuleConditionRequestDto> conditions) {
        return conditions.stream().map(condition -> RuleCondition.builder()
                                                                    .rule(rule)
                                                                    .field(condition.getField())
                                                                    .operator(condition.getOperator())
                                                                    .value(condition.getValue().trim())
                                                                    .build()
                                        )
                                        .toList();
    }

    @Transactional
    public void updateRule(Long ruleId, RuleRequestDto ruleRequestDto) {
        if (ruleId == null || ruleId <= 0) {
            throw new InvalidRuleException(ExceptionsRules.INVALID_RULE);
        }

        validateRuleRequest(ruleRequestDto);

        User user = usersService.getAuthenticatedUser();

        Rule rule = ruleRepository.findByIdAndUser_Id(ruleId, user.getId()).orElseThrow(() -> new InvalidRuleException(ExceptionsRules.RULE_NOT_FOUND));
        Category category = getValidTargetCategory(ruleRequestDto.getCategoryId(), user.getId());

        rule.setCategory(category);
        rule.setMatchType(ruleRequestDto.getMatchType());

        ruleConditionRepository.deleteByRule_Id(ruleId);
        List<RuleCondition> conditions = createConditions(rule, ruleRequestDto.getConditions());
        ruleConditionRepository.saveAll(conditions);
    }

    @Transactional
    public void deleteRule(Long ruleId) {
        if (ruleId == null || ruleId <= 0) {
            throw new InvalidRuleException(ExceptionsRules.INVALID_RULE);
        }

        User user = usersService.getAuthenticatedUser();
        Rule rule = ruleRepository.findByIdAndUser_Id(ruleId, user.getId()).orElseThrow(() -> new InvalidRuleException(ExceptionsRules.RULE_NOT_FOUND));

        ruleRepository.delete(rule);
    }

    @Transactional
    public void reorderRules(RuleOrderRequestDto ruleOrderRequestDto) {
        if (ruleOrderRequestDto == null) {
            throw new InvalidRuleException(ExceptionsRules.INVALID_RULE_ORDER);
        }

        List<Long> ruleIds = ruleOrderRequestDto.getRuleIds();

        if (ruleIds == null || ruleIds.stream().anyMatch(ruleId -> ruleId == null || ruleId <= 0)) {
            throw new InvalidRuleException(ExceptionsRules.INVALID_RULE_ORDER);
        }

        User user = usersService.getAuthenticatedUser();
        List<Rule> rules = ruleRepository.findByUser_IdOrderByPriorityAscIdAsc(user.getId());

        Map<Long, Rule> rulesById = rules.stream().collect(Collectors.toMap(rule -> rule.getId(), rule -> rule));
        Set<Long> requestedIds = new HashSet<>(ruleIds);

        if (requestedIds.size() != ruleIds.size() || !requestedIds.equals(rulesById.keySet())) {
            throw new InvalidRuleException(ExceptionsRules.INVALID_RULE_ORDER);
        }

        for (int i = 0; i < ruleIds.size(); i++) {
            Rule rule = rulesById.get(ruleIds.get(i));
            rule.setPriority(i);
        }
    }

    @Transactional
    public void saveEnabledRules(List<Long> ruleIds) {
        if (ruleIds == null || ruleIds.stream().anyMatch(ruleId -> ruleId == null || ruleId <= 0)) {
            throw new InvalidRuleException(ExceptionsRules.INVALID_RULE);
        }

        User user = usersService.getAuthenticatedUser();
        List<Rule> rules = ruleRepository.findByUser_IdOrderByPriorityAscIdAsc(user.getId());

        Set<Long> enabledRuleIds = new HashSet<>(ruleIds);
        Set<Long> availableRuleIds = rules.stream().map(rule -> rule.getId()).collect(Collectors.toSet());

        if (!availableRuleIds.containsAll(enabledRuleIds)) {
            throw new InvalidRuleException(ExceptionsRules.INVALID_RULE);
        }

        rules.forEach(rule -> rule.setEnabled(enabledRuleIds.contains(rule.getId())));
    }

    private Category getValidTargetCategory(Long categoryId, Long userId) {
        Category category = categoryRepository.findByIdAndIsGlobalTrueOrIdAndUser_Id(categoryId, categoryId, userId).orElseThrow(() -> new InvalidCategoryException(ExceptionsCategories.CATEGORY_NOT_FOUND));

        if (category.isUncategorized()) {
            throw new InvalidCategoryException(ExceptionsCategories.INVALID_TARGET_CATEGORY);
        }

        return category;
    }

    private void validateRuleRequest(RuleRequestDto ruleRequestDto) {
        if (ruleRequestDto == null
                || ruleRequestDto.getCategoryId() == null
                || ruleRequestDto.getCategoryId() <= 0
                || ruleRequestDto.getMatchType() == null) {
            throw new InvalidRuleException(ExceptionsRules.INVALID_RULE);
        }

        validateConditions(ruleRequestDto.getConditions());
    }

    private void validateConditions(List<RuleConditionRequestDto> conditions) {
        if (conditions == null || conditions.isEmpty()) {
            throw new InvalidRuleException(ExceptionsRules.CONDITIONS_REQUIRED);
        }

        if (conditions.size() > Consts.MAX_CONDITIONS) {
            throw new InvalidRuleException(ExceptionsRules.INVALID_RULE);
        }

        for (RuleConditionRequestDto condition : conditions) {
            if (condition == null
                    || condition.getField() == null
                    || condition.getOperator() == null
                    || condition.getValue() == null
                    || condition.getValue().isBlank()
                    || condition.getValue().length() > Consts.MAX_CONDITION_VALUE_LENGTH) {
                throw new InvalidRuleException(ExceptionsRules.INVALID_CONDITION);
            }

            if (!condition.getField().isValidOperator(condition.getOperator())) {
                throw new InvalidRuleException(ExceptionsRules.INVALID_OPERATOR);
            }

            switch (condition.getField()) {
                case CONCEPT -> { 
                    // No additional validation required 
                }
                case AMOUNT -> validateAmountCondition(condition);
                case DATE -> validateDateCondition(condition);
            }
        }
    }

    private void validateAmountCondition(RuleConditionRequestDto condition) {
        try {
            BigDecimal amount = new BigDecimal(condition.getValue().trim());

            if (amount.stripTrailingZeros().scale() > 2) {
                throw new InvalidRuleException(ExceptionsRules.INVALID_AMOUNT);
            }
        } catch (NumberFormatException e) {
            throw new InvalidRuleException(ExceptionsRules.INVALID_AMOUNT);
        }
    }

    private void validateDateCondition(RuleConditionRequestDto condition) {
        try {
            LocalDate.parse(condition.getValue().trim());
        } catch (DateTimeParseException e) {
            throw new InvalidRuleException(ExceptionsRules.INVALID_DATE);
        }
    }
}