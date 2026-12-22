package com.finantialWeb.FinantialWeb;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.finantialWeb.FinantialWeb.module_categories.data.CategoryJpaRepository;
import com.finantialWeb.FinantialWeb.module_categories.data.model.Category;
import com.finantialWeb.FinantialWeb.module_classification.client.ClassificationClient;
import com.finantialWeb.FinantialWeb.module_classification.client.model.PredictionOutputDto;
import com.finantialWeb.FinantialWeb.module_classification.client.model.PredictionRequestDto;
import com.finantialWeb.FinantialWeb.module_classification.client.model.PredictionResponseDto;
import com.finantialWeb.FinantialWeb.module_classification.client.model.TransactionInputDto;
import com.finantialWeb.FinantialWeb.module_classification.service.ClassificationService;
import com.finantialWeb.FinantialWeb.module_classification.utils.exceptions.ClassificationException;
import com.finantialWeb.FinantialWeb.module_imports.data.model.ClassificationSource;
import com.finantialWeb.FinantialWeb.module_imports.data.model.Transaction;
import com.finantialWeb.FinantialWeb.module_imports.utils.Consts;

@ExtendWith(MockitoExtension.class)
class ClassificationServiceTest {

    @Mock
    private ClassificationClient classificationClient;

    @Mock
    private CategoryJpaRepository categoryRepository;

    @InjectMocks
    private ClassificationService classificationService;

    private final Category uncategorized = createCategory(1L, Consts.UNCATEGORIZED);
    private final Category alimentation = createCategory(2L, "Alimentación");
    private final Category transport = createCategory(3L, "Transporte");

    private Category createCategory(Long id, String name) {
        return Category.builder()
                .id(id)
                .name(name)
                .isGlobal(true)
                .build();
    }

    private Transaction createTransaction(String concept, String amount, Category category, ClassificationSource source) {
        Transaction transaction = Transaction.createTransaction(concept, LocalDate.of(2026, 12, 5), new BigDecimal(amount));
        transaction.setCategory(category);
        transaction.setClassificationSource(source);

        return transaction;
    }

    private void mockPredictions(PredictionOutputDto... predictions) {
        when(classificationClient.predict(any(PredictionRequestDto.class))).thenReturn(new PredictionResponseDto(List.of(predictions)));
        when(categoryRepository.findByIsGlobalTrue()).thenReturn(List.of(uncategorized, alimentation, transport));
    }

    @Test
    void classifyTransactionsWithEmptyList() {
        classificationService.classifyTransactions(List.of(), Set.of(alimentation.getId(), transport.getId()));

        verifyNoInteractions(classificationClient, categoryRepository);
    }

    @Test
    void classifyTransactionsWithoutPendingTransactions() {
        Transaction ruleTransaction = createTransaction("COMPRA MERCADONA", "-45.50", alimentation, ClassificationSource.RULE);
        Transaction manualTransaction = createTransaction("GASOLINERA", "-50.00", transport, ClassificationSource.MANUAL);
        Transaction mlTransaction = createTransaction("COMPRA LIDL", "-25.00", alimentation, ClassificationSource.ML);

        classificationService.classifyTransactions(List.of(ruleTransaction, manualTransaction, mlTransaction), Set.of(alimentation.getId(), transport.getId()));

        verifyNoInteractions(classificationClient, categoryRepository);

        assertSame(alimentation, ruleTransaction.getCategory());
        assertEquals(ClassificationSource.RULE, ruleTransaction.getClassificationSource());

        assertSame(transport, manualTransaction.getCategory());
        assertEquals(ClassificationSource.MANUAL, manualTransaction.getClassificationSource());

        assertSame(alimentation, mlTransaction.getCategory());
        assertEquals(ClassificationSource.ML, mlTransaction.getClassificationSource());
    }

    @Test
    void classifyTransactionsOnlyPendingTransactions() {
        Transaction ruleTransaction = createTransaction("COMPRA MERCADONA", "-45.50", alimentation, ClassificationSource.RULE);
        Transaction pendingTransaction = createTransaction("GASOLINERA", "-50.00", uncategorized, ClassificationSource.UNCATEGORIZED);
        Transaction manualTransaction = createTransaction("COMPRA LIDL", "-25.00", alimentation, ClassificationSource.MANUAL);
        Transaction mlTransaction = createTransaction("METRO", "-10.00", transport, ClassificationSource.ML);

        mockPredictions(new PredictionOutputDto("Transporte", 0.95));

        classificationService.classifyTransactions(List.of(ruleTransaction, pendingTransaction, manualTransaction, mlTransaction), Set.of(alimentation.getId(), transport.getId()));

        ArgumentCaptor<PredictionRequestDto> captor = ArgumentCaptor.forClass(PredictionRequestDto.class);
        verify(classificationClient).predict(captor.capture());

        List<TransactionInputDto> inputs = captor.getValue().getTransactions();

        assertEquals(1, inputs.size());
        assertEquals(pendingTransaction.getConcept(), inputs.getFirst().getConcept());
        assertEquals(pendingTransaction.getAmount(), inputs.getFirst().getAmount());
        assertEquals(pendingTransaction.getDate(), inputs.getFirst().getDate());

        assertSame(transport, pendingTransaction.getCategory());
        assertEquals(ClassificationSource.ML, pendingTransaction.getClassificationSource());

        assertSame(alimentation, ruleTransaction.getCategory());
        assertEquals(ClassificationSource.RULE, ruleTransaction.getClassificationSource());

        assertSame(alimentation, manualTransaction.getCategory());
        assertEquals(ClassificationSource.MANUAL, manualTransaction.getClassificationSource());

        assertSame(transport, mlTransaction.getCategory());
        assertEquals(ClassificationSource.ML, mlTransaction.getClassificationSource());
    }

    @Test
    void classifyTransactionsAssignsCategory() {
        Transaction transaction = createTransaction("COMPRA MERCADONA", "-45.50", uncategorized, ClassificationSource.UNCATEGORIZED);

        mockPredictions(new PredictionOutputDto("Alimentación", 0.95));

        classificationService.classifyTransactions(List.of(transaction), Set.of(alimentation.getId(), transport.getId()));

        assertSame(alimentation, transaction.getCategory());
        assertEquals(ClassificationSource.ML, transaction.getClassificationSource());
    }

    @Test
    void classifyTransactionsKeepsUncategorized() {
        Transaction transaction = createTransaction("MOVIMIENTO DESCONOCIDO", "-20.00", uncategorized, ClassificationSource.UNCATEGORIZED);

        mockPredictions(new PredictionOutputDto(Consts.UNCATEGORIZED, 0.40));

        classificationService.classifyTransactions(List.of(transaction), Set.of(alimentation.getId(), transport.getId()));

        assertSame(uncategorized, transaction.getCategory());
        assertEquals(ClassificationSource.UNCATEGORIZED, transaction.getClassificationSource());
    }

    @Test
    void classifyTransactionsPreservesOrder() {
        Transaction firstTransaction = createTransaction("COMPRA MERCADONA", "-45.50", uncategorized, ClassificationSource.UNCATEGORIZED);
        Transaction secondTransaction = createTransaction("MOVIMIENTO DESCONOCIDO", "-20.00", uncategorized, ClassificationSource.UNCATEGORIZED);
        Transaction thirdTransaction = createTransaction("GASOLINERA", "-50.00", uncategorized, ClassificationSource.UNCATEGORIZED);

        mockPredictions(
                new PredictionOutputDto("Alimentación", 0.95),
                new PredictionOutputDto(Consts.UNCATEGORIZED, 0.40),
                new PredictionOutputDto("Transporte", 0.98)
        );

        classificationService.classifyTransactions(List.of(firstTransaction, secondTransaction, thirdTransaction), Set.of(alimentation.getId(), transport.getId()));

        ArgumentCaptor<PredictionRequestDto> captor = ArgumentCaptor.forClass(PredictionRequestDto.class);
        verify(classificationClient).predict(captor.capture());

        List<TransactionInputDto> inputs = captor.getValue().getTransactions();

        assertEquals(3, inputs.size());
        assertEquals(firstTransaction.getConcept(), inputs.get(0).getConcept());
        assertEquals(secondTransaction.getConcept(), inputs.get(1).getConcept());
        assertEquals(thirdTransaction.getConcept(), inputs.get(2).getConcept());

        assertSame(alimentation, firstTransaction.getCategory());
        assertEquals(ClassificationSource.ML, firstTransaction.getClassificationSource());

        assertSame(uncategorized, secondTransaction.getCategory());
        assertEquals(ClassificationSource.UNCATEGORIZED, secondTransaction.getClassificationSource());

        assertSame(transport, thirdTransaction.getCategory());
        assertEquals(ClassificationSource.ML, thirdTransaction.getClassificationSource());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 3})
    void classifyTransactionsThrowsExceptionOnInvalidPredictionCount(int predictionCount) {
        Transaction firstTransaction = createTransaction("COMPRA MERCADONA", "-45.50", uncategorized, ClassificationSource.UNCATEGORIZED);
        Transaction secondTransaction = createTransaction("GASOLINERA", "-50.00", uncategorized, ClassificationSource.UNCATEGORIZED);

        List<Transaction> transactions = List.of(firstTransaction, secondTransaction);

        PredictionOutputDto[] predictions = IntStream.range(0, predictionCount)
                .mapToObj(index -> new PredictionOutputDto("Alimentación", 0.95))
                .toArray(PredictionOutputDto[]::new);

        mockPredictions(predictions);

        Set<Long> selectedCategoryIds = Set.of(alimentation.getId(), transport.getId());
        ClassificationException exception = assertThrows(ClassificationException.class, () -> classificationService.classifyTransactions(transactions, selectedCategoryIds));

        assertEquals("The number of predictions does not match the number of transactions", exception.getMessage());

        assertSame(uncategorized, firstTransaction.getCategory());
        assertEquals(ClassificationSource.UNCATEGORIZED, firstTransaction.getClassificationSource());

        assertSame(uncategorized, secondTransaction.getCategory());
        assertEquals(ClassificationSource.UNCATEGORIZED, secondTransaction.getClassificationSource());
    }

    @Test
    void classifyTransactionsThrowsExceptionOnUnknownCategory() {
        Transaction firstTransaction = createTransaction("COMPRA MERCADONA", "-45.50", uncategorized, ClassificationSource.UNCATEGORIZED);
        Transaction secondTransaction = createTransaction("GASOLINERA", "-50.00", uncategorized, ClassificationSource.UNCATEGORIZED);

        List<Transaction> transactions = List.of(firstTransaction, secondTransaction);

        mockPredictions(
                new PredictionOutputDto("Alimentación", 0.95),
                new PredictionOutputDto("Categoría desconocida", 0.98)
        );

        Set<Long> selectedCategoryIds = Set.of(alimentation.getId(), transport.getId());
        ClassificationException exception = assertThrows(ClassificationException.class, () -> classificationService.classifyTransactions(transactions, selectedCategoryIds));

        assertEquals("Unknown global category in classification response", exception.getMessage());

        assertSame(uncategorized, firstTransaction.getCategory());
        assertEquals(ClassificationSource.UNCATEGORIZED, firstTransaction.getClassificationSource());

        assertSame(uncategorized, secondTransaction.getCategory());
        assertEquals(ClassificationSource.UNCATEGORIZED, secondTransaction.getClassificationSource());
    }

    @Test
    void classifyTransactionsPropagatesClientException() {
        Transaction transaction = createTransaction("COMPRA MERCADONA", "-45.50", uncategorized, ClassificationSource.UNCATEGORIZED);
        List<Transaction> transactions = List.of(transaction);

        ClassificationException clientException = new ClassificationException("Error communicating with the classification API");

        when(classificationClient.predict(any(PredictionRequestDto.class))).thenThrow(clientException);

        Set<Long> selectedCategoryIds = Set.of(alimentation.getId(), transport.getId());
        ClassificationException exception = assertThrows(ClassificationException.class, () -> classificationService.classifyTransactions(transactions, selectedCategoryIds));

        assertSame(clientException, exception);
        verifyNoInteractions(categoryRepository);

        assertSame(uncategorized, transaction.getCategory());
        assertEquals(ClassificationSource.UNCATEGORIZED, transaction.getClassificationSource());
    }

    @Test
    void classifyTransactionsKeepsUncategorizedWhenPredictedCategoryIsNotSelected() {
        Transaction transaction = createTransaction("COMPRA MERCADONA", "-45.50", uncategorized, ClassificationSource.UNCATEGORIZED);

        mockPredictions(new PredictionOutputDto("Alimentación", 0.99));

        classificationService.classifyTransactions(List.of(transaction), Set.of(transport.getId()));

        assertSame(uncategorized, transaction.getCategory());
        assertEquals(ClassificationSource.UNCATEGORIZED, transaction.getClassificationSource());
    }

    @Test
    void classifyTransactionsOnlyAssignsSelectedCategories() {
        Transaction firstTransaction = createTransaction("COMPRA MERCADONA", "-45.50", uncategorized, ClassificationSource.UNCATEGORIZED);
        Transaction secondTransaction = createTransaction("GASOLINERA", "-50.00", uncategorized, ClassificationSource.UNCATEGORIZED);

        mockPredictions(
                new PredictionOutputDto("Alimentación", 0.99),
                new PredictionOutputDto("Transporte", 0.98)
        );

        classificationService.classifyTransactions(List.of(firstTransaction, secondTransaction), Set.of(alimentation.getId()));

        assertSame(alimentation, firstTransaction.getCategory());
        assertEquals(ClassificationSource.ML, firstTransaction.getClassificationSource());

        assertSame(uncategorized, secondTransaction.getCategory());
        assertEquals(ClassificationSource.UNCATEGORIZED, secondTransaction.getClassificationSource());
    }

    @Test
    void classifyTransactionsDoesNotCallClassifierWhenNoCategoriesAreSelected() {
        Transaction transaction = createTransaction("COMPRA MERCADONA", "-45.50", uncategorized, ClassificationSource.UNCATEGORIZED);

        classificationService.classifyTransactions(List.of(transaction), Set.of());

        assertSame(uncategorized, transaction.getCategory());
        assertEquals(ClassificationSource.UNCATEGORIZED, transaction.getClassificationSource());

        verifyNoInteractions(classificationClient, categoryRepository);
    }
}