package com.finantialWeb.FinantialWeb.module_rules.data;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleCondition;

public interface RuleConditionJpaRepository extends JpaRepository<RuleCondition, Long>, JpaSpecificationExecutor<RuleCondition> {

    List<RuleCondition> findByRule_Id(Long ruleId);

    List<RuleCondition> findByRule_IdInOrderByIdAsc(List<Long> ruleIds);

    void deleteByRule_Id(Long ruleId);
}