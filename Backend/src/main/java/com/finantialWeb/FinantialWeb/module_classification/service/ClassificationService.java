package com.finantialWeb.FinantialWeb.module_classification.service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.finantialWeb.FinantialWeb.module_categories.data.CategoryJpaRepository;
import com.finantialWeb.FinantialWeb.module_categories.data.model.Category;
import com.finantialWeb.FinantialWeb.module_classification.client.ClassificationClient;
import com.finantialWeb.FinantialWeb.module_classification.client.model.PredictionOutputDto;
import com.finantialWeb.FinantialWeb.module_classification.client.model.PredictionRequestDto;
import com.finantialWeb.FinantialWeb.module_classification.client.model.TransactionInputDto;
import com.finantialWeb.FinantialWeb.module_classification.utils.exceptions.ClassificationException;
import com.finantialWeb.FinantialWeb.module_imports.data.model.ClassificationSource;
import com.finantialWeb.FinantialWeb.module_imports.data.model.Transaction;
import com.finantialWeb.FinantialWeb.module_imports.utils.Consts;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClassificationService {

    private final ClassificationClient classificationClient;
    private final CategoryJpaRepository categoryRepository;

    @SuppressWarnings("null")
    public void classifyTransactions(List<Transaction> transactions, Set<Long> selectedCategoryIds) {
        List<Transaction> pendingTransactions = transactions.stream().filter(transaction -> transaction.getClassificationSource() == ClassificationSource.UNCATEGORIZED).toList();

        if (pendingTransactions.isEmpty() || selectedCategoryIds.isEmpty()) {
            return;
        }

        PredictionRequestDto request = buildPredictionRequest(pendingTransactions);
        List<PredictionOutputDto> predictions = classificationClient.predict(request).getPredictions();

        Map<String, Category> categories = categoryRepository.findByIsGlobalTrue().stream().collect(Collectors.toMap(Category::getName, Function.identity()));

        validatePredictions(pendingTransactions, predictions, categories);
        applyPredictions(pendingTransactions, predictions, categories, selectedCategoryIds);
    }

    private PredictionRequestDto buildPredictionRequest(List<Transaction> transactions) {
        List<TransactionInputDto> inputs = transactions.stream().map(transaction -> new TransactionInputDto(transaction.getConcept(), transaction.getAmount(), transaction.getDate())).toList();

        return new PredictionRequestDto(inputs);
    }

    private void validatePredictions(List<Transaction> transactions, List<PredictionOutputDto> predictions, Map<String, Category> categories) {
        if (transactions.size() != predictions.size()) {
            throw new ClassificationException("The number of predictions does not match the number of transactions");
        }

        for (PredictionOutputDto prediction : predictions) {
            if (!categories.containsKey(prediction.getCategory())) {
                throw new ClassificationException("Unknown global category in classification response");
            }
        }
    }

    private void applyPredictions(List<Transaction> transactions, List<PredictionOutputDto> predictions, Map<String, Category> categories, Set<Long> selectedCategoryIds) {
        for (int i = 0; i < transactions.size(); i++) {
            String categoryName = predictions.get(i).getCategory();
            Category category = categories.get(categoryName);

            if (Consts.UNCATEGORIZED.equals(categoryName) || !selectedCategoryIds.contains(category.getId())) {
                continue;
            }

            Transaction transaction = transactions.get(i);
            transaction.setCategory(category);
            transaction.setClassificationSource(ClassificationSource.ML);
        }
    }
}