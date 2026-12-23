package com.finantialWeb.FinantialWeb.module_imports.data;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.finantialWeb.FinantialWeb.module_imports.data.model.RuleApplicationChange;

public interface RuleApplicationChangeJpaRepository extends JpaRepository<RuleApplicationChange, Long>, JpaSpecificationExecutor<RuleApplicationChange> {

    List<RuleApplicationChange> findByUser_Id(Long userId);

    void deleteByUser_Id(Long userId);

    boolean existsByUser_IdAndTransaction_ImportFile_Id(Long userId, Long importId);

    void deleteByUser_IdAndTransaction_ImportFile_Id(Long userId, Long importId);
}