package com.finantialWeb.FinantialWeb.module_categories.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.finantialWeb.FinantialWeb.module_categories.controller.model.CategoryDto;
import com.finantialWeb.FinantialWeb.module_categories.data.CategoryJpaRepository;
import com.finantialWeb.FinantialWeb.module_categories.data.UserCategoryJpaRepository;
import com.finantialWeb.FinantialWeb.module_categories.data.model.Category;
import com.finantialWeb.FinantialWeb.module_categories.data.model.UserCategory;
import com.finantialWeb.FinantialWeb.module_categories.utils.Consts;
import com.finantialWeb.FinantialWeb.module_categories.utils.exceptions.ExceptionsCategories;
import com.finantialWeb.FinantialWeb.module_categories.utils.exceptions.InvalidCategoryException;
import com.finantialWeb.FinantialWeb.module_imports.data.RuleApplicationChangeJpaRepository;
import com.finantialWeb.FinantialWeb.module_imports.data.TransactionJpaRepository;
import com.finantialWeb.FinantialWeb.module_imports.data.model.ClassificationSource;
import com.finantialWeb.FinantialWeb.module_imports.data.model.Transaction;
import com.finantialWeb.FinantialWeb.module_users.data.model.User;
import com.finantialWeb.FinantialWeb.module_users.service.UsersService;
import com.finantialWeb.FinantialWeb.module_users.utils.exceptions.ExceptionsUsers;
import com.finantialWeb.FinantialWeb.module_users.utils.exceptions.UserNotFoundException;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class CategoriesService {

    private final UsersService usersService;
    private final CategoryJpaRepository categoryRepository;
    private final UserCategoryJpaRepository usercategoryRepository;
    private final TransactionJpaRepository transactionRepository;
    private final RuleApplicationChangeJpaRepository ruleApplicationChangeRepository;

    public List<CategoryDto> getAllCategories() {
        User user = getAuthenticatedUser();

        return categoryRepository.findByIsGlobalTrueOrUser_IdOrderByIdAsc(user.getId())
                                        .stream()
                                        .map(CategoryDto::from)
                                        .toList();
    }

    public List<Long> getSelectedCategories() {
        Long userId = getAuthenticatedUser().getId();
        Long uncategorizedId = getUncategorizedCategory().getId();

        return usercategoryRepository.findById_UserId(userId)
                                            .stream()
                                            .map(userCategory -> userCategory.getId().getCategoryId())
                                            .filter(categoryId -> !categoryId.equals(uncategorizedId))
                                            .toList();
    }

    @SuppressWarnings("java:S1612")
    @Transactional 
    public void saveSelectedCategories(List<Long> categoryIds) {
        Long userId = getAuthenticatedUser().getId();
        List<UserCategory> previousCategories = usercategoryRepository.findById_UserId(userId);

        if (categoryIds == null) {
            usercategoryRepository.deleteAll(previousCategories);
            return;
        }

        if (categoryIds.contains(null)) {
            throw new InvalidCategoryException(ExceptionsCategories.INVALID_CATEGORY);
        }

        Set<Long> selectedCategoriesIds = new HashSet<>(categoryIds);
        selectedCategoriesIds.remove(getUncategorizedCategory().getId());
        Set<Long> availableCategoryIds = categoryRepository.findByIsGlobalTrueOrUser_IdOrderByIdAsc(userId)
                                                                .stream()
                                                                .map(category -> category.getId())
                                                                .collect(Collectors.toSet());

        if (!availableCategoryIds.containsAll(selectedCategoriesIds)) {
            throw new InvalidCategoryException(ExceptionsCategories.CATEGORY_NOT_FOUND);
        }

        Set<Long> currentCategoryIds = previousCategories.stream()
                                                            .map(category -> category.getId().getCategoryId())
                                                            .collect(Collectors.toSet());

        List<UserCategory> categoriesToDelete = previousCategories.stream()
                                                                    .filter(category -> !selectedCategoriesIds.contains(category.getId().getCategoryId()))
                                                                    .toList();

        List<UserCategory> categoriesToAdd = selectedCategoriesIds.stream()
                                                            .filter(categoryId -> !currentCategoryIds.contains(categoryId))
                                                            .map(categoryId -> UserCategory.createUserCategory(userId, categoryId))
                                                            .toList();

        usercategoryRepository.deleteAll(categoriesToDelete);
        usercategoryRepository.saveAll(categoriesToAdd);
    }

    @Transactional
    public CategoryDto createCategory(String name) {
        User user = getAuthenticatedUser();

        if (name == null || name.isBlank()) {
            throw new InvalidCategoryException(ExceptionsCategories.INVALID_CATEGORY);
        }

        name = name.trim();

        if (categoryRepository.existsByNameAndIsGlobalTrueOrNameAndUser_Id(name, name, user.getId())) {
            throw new InvalidCategoryException(ExceptionsCategories.CATEGORY_ALREADY_EXISTS);
        }

        Category category = new Category();
        category.setName(name);
        category.setGlobal(false);
        category.setUser(user);

        Category categoryCreated = categoryRepository.save(category);

        return CategoryDto.from(categoryCreated);
    }

    @Transactional
    public void deleteCategory(Long categoryId) {
        User user = getAuthenticatedUser();

        Category category = categoryRepository.findByIdAndUser_IdAndIsGlobalFalse(categoryId, user.getId()).orElseThrow(() -> new InvalidCategoryException(ExceptionsCategories.CATEGORY_NOT_FOUND));
        Category uncategorized = categoryRepository.findByNameAndIsGlobalTrue(Consts.UNCATEGORIZED).orElseThrow(() -> new InvalidCategoryException(ExceptionsCategories.CATEGORY_NOT_FOUND));

        List<Transaction> transactions = transactionRepository.findByCategory_Id(categoryId);
        transactions.forEach(transaction -> {
            transaction.setCategory(uncategorized);
            transaction.setClassificationSource(ClassificationSource.UNCATEGORIZED);
        });

        ruleApplicationChangeRepository.deleteByUser_Id(user.getId());
        ruleApplicationChangeRepository.flush();
        categoryRepository.delete(category);
    }

    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        return usersService.findByUsername(username).orElseThrow(() -> new UserNotFoundException(ExceptionsUsers.USER_NOT_FOUND));
    }

    private Category getUncategorizedCategory() {
        return categoryRepository.findByNameAndIsGlobalTrue(Consts.UNCATEGORIZED).orElseThrow(() -> new InvalidCategoryException(ExceptionsCategories.CATEGORY_NOT_FOUND));
    }
}