package com.finantialWeb.FinantialWeb.module_imports.data;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.finantialWeb.FinantialWeb.module_imports.data.model.Transaction;

public interface TransactionJpaRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {

    List<Transaction> findByImportFile_Id(Long importId);

    List<Transaction> findByCategory_Id(Long categoryId);
}
