package com.finantialWeb.FinantialWeb.module_rules.data;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.finantialWeb.FinantialWeb.module_rules.data.model.Rule;

public interface RuleJpaRepository extends JpaRepository<Rule, Long>, JpaSpecificationExecutor<Rule> {

    Optional<Rule> findByIdAndUser_Id(Long ruleId, Long userId);

    List<Rule> findByUser_IdOrderByPriorityAscIdAsc(Long userId);

    List<Rule> findByUser_IdAndEnabledTrueOrderByPriorityAscIdAsc(Long userId);

    Optional<Rule> findFirstByUser_IdOrderByPriorityDescIdDesc(Long userId);

    long countByUser_Id(Long userId);
}