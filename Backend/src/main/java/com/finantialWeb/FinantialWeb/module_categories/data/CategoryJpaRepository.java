package com.finantialWeb.FinantialWeb.module_categories.data;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.finantialWeb.FinantialWeb.module_categories.data.model.Category;

public interface CategoryJpaRepository extends JpaRepository<Category, Long>, JpaSpecificationExecutor<Category> {

    List<Category> findByIsGlobalTrueOrUser_IdOrderByIdAsc(Long userId);

    Optional<Category>findByNameAndIsGlobalTrue(String name);

    Optional<Category> findByIdAndUser_IdAndIsGlobalFalse(Long categoryId, Long userId);

    Optional<Category> findByIdAndIsGlobalTrueOrIdAndUser_Id(Long globalCategoryId, Long userCategoryId, Long userId);

    boolean existsByNameAndIsGlobalTrueOrNameAndUser_Id(String globalName, String userName, Long userId);

    List<Category> findByIsGlobalTrue();
}
