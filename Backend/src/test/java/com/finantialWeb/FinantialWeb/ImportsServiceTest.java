package com.finantialWeb.FinantialWeb;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.finantialWeb.FinantialWeb.module_categories.data.CategoryJpaRepository;
import com.finantialWeb.FinantialWeb.module_categories.data.model.Category;
import com.finantialWeb.FinantialWeb.module_categories.service.CategoriesService;
import com.finantialWeb.FinantialWeb.module_classification.client.ClassificationClient;
import com.finantialWeb.FinantialWeb.module_classification.client.model.PredictionOutputDto;
import com.finantialWeb.FinantialWeb.module_classification.client.model.PredictionRequestDto;
import com.finantialWeb.FinantialWeb.module_classification.client.model.PredictionResponseDto;
import com.finantialWeb.FinantialWeb.module_classification.service.ClassificationService;
import com.finantialWeb.FinantialWeb.module_classification.utils.exceptions.ClassificationException;
import com.finantialWeb.FinantialWeb.module_imports.controller.model.ImportResponseDto;
import com.finantialWeb.FinantialWeb.module_imports.data.ImportJpaRepository;
import com.finantialWeb.FinantialWeb.module_imports.data.RuleApplicationChangeJpaRepository;
import com.finantialWeb.FinantialWeb.module_imports.data.TransactionJpaRepository;
import com.finantialWeb.FinantialWeb.module_imports.data.model.ClassificationSource;
import com.finantialWeb.FinantialWeb.module_imports.data.model.Import;
import com.finantialWeb.FinantialWeb.module_imports.data.model.Transaction;
import com.finantialWeb.FinantialWeb.module_imports.parser.CaixaBankImportParser;
import com.finantialWeb.FinantialWeb.module_imports.service.ImportsService;
import com.finantialWeb.FinantialWeb.module_imports.utils.Consts;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.InvalidImportException;
import com.finantialWeb.FinantialWeb.module_rules.data.model.Rule;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleCondition;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.RuleField;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.RuleOperator;
import com.finantialWeb.FinantialWeb.module_rules.service.RuleEngine;
import com.finantialWeb.FinantialWeb.module_rules.service.RulesService;
import com.finantialWeb.FinantialWeb.module_rules.service.model.RuleSet;
import com.finantialWeb.FinantialWeb.module_users.data.model.User;
import com.finantialWeb.FinantialWeb.module_users.service.UsersService;

@ExtendWith(MockitoExtension.class)
class ImportsServiceTest {

    @Mock
    private UsersService usersService;

    @Mock
    private ImportJpaRepository importRepository;

    @Mock
    private TransactionJpaRepository transactionRepository;

    @Mock
    private CategoriesService categoriesService;

    @Mock
    private CategoryJpaRepository categoryRepository;

    @Mock
    private RuleApplicationChangeJpaRepository ruleApplicationChangeRepository;

    @Mock
    private RulesService rulesService;

    @Mock
    private ClassificationClient classificationClient;

    @Captor
    private ArgumentCaptor<List<Transaction>> transactionsCaptor;

    private ImportsService importsService;

    private final User user = User.builder().id(1L).username("testUser").build();

    private final Category uncategorized = createCategory(1L, Consts.UNCATEGORIZED);
    private final Category alimentation = createCategory(2L, "Alimentación");
    private final Category transport = createCategory(3L, "Transporte");
    private final Category supermarket = Category.builder().id(4L).name("Supermercado").isGlobal(false).user(user).build();

    @BeforeEach
    void setUp() {
        RuleEngine ruleEngine = new RuleEngine();
        ClassificationService classificationService = new ClassificationService(classificationClient, categoryRepository);

        importsService = new ImportsService(usersService, importRepository, transactionRepository, categoriesService, categoryRepository, ruleApplicationChangeRepository, rulesService, ruleEngine, classificationService, List.of(new CaixaBankImportParser()));

        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user.getUsername(), null, List.of()));

        when(usersService.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private Category createCategory(Long id, String name) {
        return Category.builder()
                .id(id)
                .name(name)
                .isGlobal(true)
                .build();
    }

    private MockMultipartFile createCsvFile(String rows) {
        String content = "Concepto;Fecha;Importe\n" + rows;

        return new MockMultipartFile("file", "movimientos.csv", "text/csv", content.getBytes(StandardCharsets.UTF_8));
    }

    private void mockEmptyRules() {
        when(rulesService.getEnabledRules()).thenReturn(new RuleSet(List.of(), Map.of()));
    }

    private void mockSupermarketRule() {
        Rule rule = Rule.builder()
                .id(1L)
                .user(user)
                .category(supermarket)
                .priority(1)
                .build();

        RuleCondition condition = RuleCondition.builder()
                .id(1L)
                .rule(rule)
                .field(RuleField.CONCEPT)
                .operator(RuleOperator.CONTAINS)
                .value("MERCADONA")
                .build();

        when(rulesService.getEnabledRules()).thenReturn(new RuleSet(List.of(rule), Map.of(rule.getId(), List.of(condition))));
    }

    private void mockSelectedCategories(Long... categoryIds) {
        when(categoriesService.getSelectedCategories()).thenReturn(List.of(categoryIds));
    }

    private void mockPredictions(PredictionOutputDto... predictions) {
        when(classificationClient.predict(any(PredictionRequestDto.class))).thenReturn(new PredictionResponseDto(List.of(predictions)));
        when(categoryRepository.findByIsGlobalTrue()).thenReturn(List.of(uncategorized, alimentation, transport));
    }

    private void mockPersistence() {
        when(categoryRepository.findByNameAndIsGlobalTrue(Consts.UNCATEGORIZED)).thenReturn(Optional.of(uncategorized));

        when(importRepository.save(any(Import.class))).thenAnswer(invocation -> {
            Import importFile = invocation.getArgument(0);
            importFile.setId(1L);

            return importFile;
        });

        when(transactionRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<Transaction> transactions = invocation.getArgument(0);

            for (int i = 0; i < transactions.size(); i++) {
                transactions.get(i).setId(i + 1L);
            }

            return transactions;
        });
    }

    private List<Transaction> getSavedTransactions() {
        verify(transactionRepository).saveAll(transactionsCaptor.capture());

        return transactionsCaptor.getValue();
    }

    private MockMultipartFile prepareMachineLearningImport() {
        MockMultipartFile file = createCsvFile("""
                COMPRA MERCADONA;05/12/2026;-45,50
                GASOLINERA;06/12/2026;-50,00
                """);

        mockEmptyRules();
        mockSelectedCategories(alimentation.getId(), transport.getId(), supermarket.getId());
        mockPredictions(new PredictionOutputDto("Alimentación", 0.95),
                        new PredictionOutputDto("Transporte", 0.98));
        mockPersistence();

        return file;
    }

    @Test
    void importCsvAppliesMachineLearning() throws IOException {
        MockMultipartFile file = prepareMachineLearningImport();

        importsService.importFile(file, "CAIXABANK");
        List<Transaction> transactions = getSavedTransactions();

        assertEquals(2, transactions.size());

        Transaction firstTransaction = transactions.get(0);
        Transaction secondTransaction = transactions.get(1);

        assertEquals("COMPRA MERCADONA", firstTransaction.getConcept());
        assertEquals(LocalDate.of(2026, 12, 5), firstTransaction.getDate());
        assertEquals(new BigDecimal("-45.50"), firstTransaction.getAmount());
        assertSame(alimentation, firstTransaction.getCategory());
        assertEquals(ClassificationSource.ML, firstTransaction.getClassificationSource());

        assertEquals("GASOLINERA", secondTransaction.getConcept());
        assertEquals(LocalDate.of(2026, 12, 6), secondTransaction.getDate());
        assertEquals(new BigDecimal("-50.00"), secondTransaction.getAmount());
        assertSame(transport, secondTransaction.getCategory());
        assertEquals(ClassificationSource.ML, secondTransaction.getClassificationSource());
    }

    @Test
    void importCsvPersistsImportAndTransactions() throws IOException {
        MockMultipartFile file = prepareMachineLearningImport();

        importsService.importFile(file, "CAIXABANK");
        List<Transaction> transactions = getSavedTransactions();

        assertEquals(2, transactions.size());

        Transaction firstTransaction = transactions.get(0);
        Transaction secondTransaction = transactions.get(1);

        Import importFile = firstTransaction.getImportFile();

        assertNotNull(importFile);
        assertEquals(1L, importFile.getId());
        assertEquals("movimientos", importFile.getFilename());
        assertEquals("CAIXABANK", importFile.getBank());
        assertSame(user, importFile.getUser());
        assertNotNull(importFile.getImportedAt());

        assertSame(importFile, secondTransaction.getImportFile());

        verify(importRepository).save(importFile);
        verify(ruleApplicationChangeRepository).deleteByUser_Id(user.getId());
    }

    @Test
    void importCsvReturnsCorrectResponse() throws IOException {
        MockMultipartFile file = prepareMachineLearningImport();

        ImportResponseDto response = importsService.importFile(file, "CAIXABANK");

        assertEquals(1L, response.getId());
        assertEquals("movimientos", response.getFilename());
        assertEquals(2, response.getTransactions().size());
        assertEquals(1L, response.getTransactions().get(0).getId());
        assertEquals(2L, response.getTransactions().get(1).getId());
        assertEquals(alimentation.getId(), response.getTransactions().get(0).getCategoryId());
        assertEquals(transport.getId(), response.getTransactions().get(1).getCategoryId());
        assertFalse(response.isCanUndoRules());
        assertNull(response.getWarning());
    }

    @Test
    void importCsvAppliesRulesBeforeMachineLearning() throws IOException {
        MockMultipartFile file = createCsvFile("""
                COMPRA MERCADONA;05/12/2026;-45,50
                GASOLINERA;06/12/2026;-50,00
                """);

        mockSupermarketRule();
        mockSelectedCategories(alimentation.getId(), transport.getId(), supermarket.getId());
        mockPredictions(new PredictionOutputDto("Transporte", 0.98));
        mockPersistence();

        ImportResponseDto response = importsService.importFile(file, "CAIXABANK");

        ArgumentCaptor<PredictionRequestDto> captor = ArgumentCaptor.forClass(PredictionRequestDto.class);
        verify(classificationClient).predict(captor.capture());

        PredictionRequestDto request = captor.getValue();

        assertEquals(1, request.getTransactions().size());
        assertEquals("GASOLINERA", request.getTransactions().getFirst().getConcept());

        List<Transaction> transactions = getSavedTransactions();

        assertEquals(2, transactions.size());

        assertSame(supermarket, transactions.get(0).getCategory());
        assertEquals(ClassificationSource.RULE, transactions.get(0).getClassificationSource());

        assertSame(transport, transactions.get(1).getCategory());
        assertEquals(ClassificationSource.ML, transactions.get(1).getClassificationSource());

        assertEquals(supermarket.getId(), response.getTransactions().get(0).getCategoryId());
        assertEquals(transport.getId(), response.getTransactions().get(1).getCategoryId());
        assertNull(response.getWarning());
    }

    @Test
    void importCsvKeepsUncategorizedTransactions() throws IOException {
        MockMultipartFile file = createCsvFile("""
                COMPRA MERCADONA;05/12/2026;-45,50
                MOVIMIENTO DESCONOCIDO;06/12/2026;-20,00
                """);

        mockEmptyRules();
        mockSelectedCategories(alimentation.getId(), transport.getId(), supermarket.getId());
        mockPredictions(new PredictionOutputDto("Alimentación", 0.95),
                        new PredictionOutputDto(Consts.UNCATEGORIZED, 0.40));
        mockPersistence();

        ImportResponseDto response = importsService.importFile(file, "CAIXABANK");
        List<Transaction> transactions = getSavedTransactions();

        assertEquals(2, transactions.size());

        assertSame(alimentation, transactions.get(0).getCategory());
        assertEquals(ClassificationSource.ML, transactions.get(0).getClassificationSource());

        assertSame(uncategorized, transactions.get(1).getCategory());
        assertEquals(ClassificationSource.UNCATEGORIZED, transactions.get(1).getClassificationSource());

        assertEquals(uncategorized.getId(), response.getTransactions().get(1).getCategoryId());
        assertNull(response.getWarning());
    }

    @Test
    void importCsvContinuesWhenClassificationFails() throws IOException {
        MockMultipartFile file = createCsvFile("""
                COMPRA MERCADONA;05/12/2026;-45,50
                GASOLINERA;06/12/2026;-50,00
                """);

        mockSupermarketRule();
        mockSelectedCategories(alimentation.getId(), transport.getId(), supermarket.getId());
        when(classificationClient.predict(any(PredictionRequestDto.class))).thenThrow(new ClassificationException("Error communicating with the classification API"));
        mockPersistence();

        ImportResponseDto response = importsService.importFile(file, "CAIXABANK");
        List<Transaction> transactions = getSavedTransactions();

        assertEquals(2, transactions.size());

        assertSame(supermarket, transactions.get(0).getCategory());
        assertEquals(ClassificationSource.RULE, transactions.get(0).getClassificationSource());

        assertSame(uncategorized, transactions.get(1).getCategory());
        assertEquals(ClassificationSource.UNCATEGORIZED, transactions.get(1).getClassificationSource());

        verify(importRepository).save(any(Import.class));
        verify(ruleApplicationChangeRepository).deleteByUser_Id(user.getId());

        assertEquals(1L, response.getId());
        assertEquals(2, response.getTransactions().size());
        assertEquals(supermarket.getId(), response.getTransactions().get(0).getCategoryId());
        assertEquals(uncategorized.getId(), response.getTransactions().get(1).getCategoryId());
        assertEquals(Consts.CLASSIFICATION_WARNING, response.getWarning());
        assertFalse(response.isCanUndoRules());
    }

    @Test
    void importCsvDoesNotCallClassifierWhenAllTransactionsMatchRules() throws IOException {
        MockMultipartFile file = createCsvFile("""
                COMPRA MERCADONA;05/12/2026;-45,50
                MERCADONA BARCELONA;06/12/2026;-25,00
                """);

        mockSupermarketRule();
        mockSelectedCategories(alimentation.getId(), transport.getId(), supermarket.getId());
        mockPersistence();

        ImportResponseDto response = importsService.importFile(file, "CAIXABANK");

        verifyNoInteractions(classificationClient);

        List<Transaction> transactions = getSavedTransactions();

        assertEquals(2, transactions.size());

        for (Transaction transaction : transactions) {
            assertSame(supermarket, transaction.getCategory());
            assertEquals(ClassificationSource.RULE, transaction.getClassificationSource());
        }

        assertNull(response.getWarning());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            ";06/12/2026;-50,00",
            "GASOLINERA;;-50,00",
            "GASOLINERA;06/12/2026;",
            "GASOLINERA;31/02/2026;-50,00",
            "GASOLINERA;06/12/2026;INVALID",
            "GASOLINERA;06/12/2026;-50,123",
            "GASOLINERA;06/12/2026"
    })
    void importCsvRejectsInvalidRows(String invalidRow) {
        MockMultipartFile file = createCsvFile("COMPRA MERCADONA;05/12/2026;-45,50\n" + invalidRow);

        assertThrows(InvalidImportException.class, () -> importsService.importFile(file, "CAIXABANK"));

        verifyNoInteractions(rulesService, classificationClient, categoriesService, importRepository, transactionRepository, ruleApplicationChangeRepository);
    }

    @Test
    void importCsvKeepsUncategorizedWhenPredictedCategoryIsNotSelected() throws IOException {
        mockEmptyRules();
        mockSelectedCategories(transport.getId());
        mockPredictions(new PredictionOutputDto("Alimentación", 0.99));
        mockPersistence();

        MockMultipartFile file = createCsvFile("COMPRA MERCADONA;05/12/2026;-45,50");
        ImportResponseDto response = importsService.importFile(file, "CAIXABANK");
        List<Transaction> transactions = getSavedTransactions();

        assertEquals(1, transactions.size());
        assertSame(uncategorized, transactions.getFirst().getCategory());
        assertEquals(ClassificationSource.UNCATEGORIZED, transactions.getFirst().getClassificationSource());

        assertNull(response.getWarning());
    }

    @Test
    void importCsvAppliesRulesToUnselectedCategories() throws IOException {
        mockSupermarketRule();
        mockSelectedCategories(transport.getId());
        mockPredictions(new PredictionOutputDto("Transporte", 0.98));
        mockPersistence();

        MockMultipartFile file = createCsvFile("""
                COMPRA MERCADONA;05/12/2026;-45,50
                GASOLINERA;06/12/2026;-50,00
                """);

        ImportResponseDto response = importsService.importFile(file, "CAIXABANK");
        List<Transaction> transactions = getSavedTransactions();

        assertEquals(2, transactions.size());

        assertSame(supermarket, transactions.get(0).getCategory());
        assertEquals(ClassificationSource.RULE, transactions.get(0).getClassificationSource());

        assertSame(transport, transactions.get(1).getCategory());
        assertEquals(ClassificationSource.ML, transactions.get(1).getClassificationSource());

        assertNull(response.getWarning());
    }

    @Test
    void importCsvAppliesRulesWithoutSelectedCategories() throws IOException {
        mockSupermarketRule();
        mockSelectedCategories();
        mockPersistence();

        MockMultipartFile file = createCsvFile("""
                COMPRA MERCADONA;05/12/2026;-45,50
                GASOLINERA;06/12/2026;-50,00
                """);

        ImportResponseDto response = importsService.importFile(file, "CAIXABANK");
        List<Transaction> transactions = getSavedTransactions();

        assertEquals(2, transactions.size());

        assertSame(supermarket, transactions.get(0).getCategory());
        assertEquals(ClassificationSource.RULE, transactions.get(0).getClassificationSource());

        assertSame(uncategorized, transactions.get(1).getCategory());
        assertEquals(ClassificationSource.UNCATEGORIZED, transactions.get(1).getClassificationSource());

        assertNull(response.getWarning());

        verifyNoInteractions(classificationClient);
    }
}