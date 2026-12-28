package com.finantialWeb.FinantialWeb.module_imports.data;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.finantialWeb.FinantialWeb.module_imports.data.model.Import;

public interface ImportJpaRepository extends JpaRepository<Import, Long>, JpaSpecificationExecutor<Import> {

    List<Import> findByUser_IdOrderByImportedAtDescIdDesc(Long userId);

    Optional<Import> findFirstByUser_IdOrderByImportedAtDescIdDesc(Long userId);

    Optional<Import> findByIdAndUser_Id(Long importId, Long userId);

    long countByUser_IdAndIdIn(Long userId, Set<Long> importIds);
}
