package com.finantialWeb.FinantialWeb.module_imports.service;

import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.*;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.finantialWeb.FinantialWeb.module_categories.data.CategoryJpaRepository;
import com.finantialWeb.FinantialWeb.module_categories.data.model.Category;
import com.finantialWeb.FinantialWeb.module_categories.service.CategoriesService;
import com.finantialWeb.FinantialWeb.module_categories.utils.exceptions.ExceptionsCategories;
import com.finantialWeb.FinantialWeb.module_categories.utils.exceptions.InvalidCategoryException;
import com.finantialWeb.FinantialWeb.module_classification.service.ClassificationService;
import com.finantialWeb.FinantialWeb.module_classification.utils.exceptions.ClassificationException;
import com.finantialWeb.FinantialWeb.module_imports.controller.model.ImportResponseDto;
import com.finantialWeb.FinantialWeb.module_imports.controller.model.ImportSummaryDto;
import com.finantialWeb.FinantialWeb.module_imports.data.ImportJpaRepository;
import com.finantialWeb.FinantialWeb.module_imports.data.RuleApplicationChangeJpaRepository;
import com.finantialWeb.FinantialWeb.module_imports.data.TransactionJpaRepository;
import com.finantialWeb.FinantialWeb.module_imports.data.model.ClassificationSource;
import com.finantialWeb.FinantialWeb.module_imports.data.model.Import;
import com.finantialWeb.FinantialWeb.module_imports.data.model.RuleApplicationChange;
import com.finantialWeb.FinantialWeb.module_imports.data.model.Transaction;
import com.finantialWeb.FinantialWeb.module_imports.utils.Consts;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.ExceptionsImports;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.InvalidImportException;
import com.finantialWeb.FinantialWeb.module_rules.data.model.Rule;
import com.finantialWeb.FinantialWeb.module_rules.service.RuleEngine;
import com.finantialWeb.FinantialWeb.module_rules.service.RulesService;
import com.finantialWeb.FinantialWeb.module_rules.service.model.RuleSet;
import com.finantialWeb.FinantialWeb.module_users.data.model.User;
import com.finantialWeb.FinantialWeb.module_users.service.UsersService;
import com.finantialWeb.FinantialWeb.module_users.utils.exceptions.ExceptionsUsers;
import com.finantialWeb.FinantialWeb.module_users.utils.exceptions.UserNotFoundException;

import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class ImportsService {

    private final UsersService usersService;
    private final ImportJpaRepository importRepository;
    private final TransactionJpaRepository transactionRepository;
    private final CategoriesService categoriesService;
    private final CategoryJpaRepository categoryRepository;
    private final RuleApplicationChangeJpaRepository ruleApplicationChangeRepository;
    private final RulesService rulesService;
    private final RuleEngine ruleEngine;
    private final ClassificationService classificationService;

    @Transactional(readOnly = true)
    public List<ImportSummaryDto> getAllImports() {
        User user = getAuthenticatedUser();

        return importRepository.findByUser_IdOrderByImportedAtDescIdDesc(user.getId())
                                    .stream()
                                    .map(ImportSummaryDto::from)
                                    .toList();
    }

    @Transactional(readOnly = true)
    public ImportResponseDto getLatestImport() {
        User user = getAuthenticatedUser();
        Import importFile = importRepository.findFirstByUser_IdOrderByImportedAtDescIdDesc(user.getId()).orElse(null);

        if (importFile == null) {
            return null;
        }

        return buildImportResponse(importFile, user.getId());
    }

    @Transactional(readOnly = true)
    public ImportResponseDto getImport(Long importId) {
        User user = getAuthenticatedUser();
        Import importFile = importRepository.findByIdAndUser_Id(importId, user.getId()).orElseThrow(() -> new InvalidImportException(ExceptionsImports.IMPORT_NOT_FOUND));

        return buildImportResponse(importFile, user.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public ImportResponseDto importCsv(MultipartFile file) throws IOException {
        validateFile(file);
        User user = getAuthenticatedUser();

        // Parse and validate all transactions before persisting them to the database.
        List<Transaction> transactions = new ArrayList<>();

        try (
            InputStreamReader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
            CSVParser parser = CSVFormat.DEFAULT.builder()
                                                    .setDelimiter(';')
                                                    .get()
                                                    .parse(reader)
            )
        {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
            Category uncategorized = categoryRepository.findByNameAndIsGlobalTrue(Consts.UNCATEGORIZED).orElseThrow();
            boolean headersFound = false;

            for (CSVRecord csvRecord : parser) {

                if (!headersFound) {
                    headersFound = isCsvHeader(csvRecord);
                    continue;
                }

                if (validateCsvRow(csvRecord)) {
                    if (transactions.size() >= Consts.MAX_TRANSACTIONS) {
                        throw new InvalidImportException(ExceptionsImports.INVALID_FILE);
                    }

                    transactions.add(parseTransaction(csvRecord, formatter, uncategorized));
                }
            }

            if (!headersFound) {
                throw new InvalidImportException(ExceptionsImports.INVALID_HEADERS);
            }
        }

        if (transactions.isEmpty()) {
            throw new InvalidImportException(ExceptionsImports.EMPTY_FILE);
        }

        applyRules(transactions, false);
        String warning = applyMachineLearning(transactions);
        String filename = file.getOriginalFilename();

        if (filename.length() > Consts.MAX_STRING_LENGTH) {
            filename = filename.substring(0, Consts.MAX_STRING_LENGTH - 4) + ".csv";
        }

        Import importFile = Import.builder()
                                    .filename(filename)
                                    .bank("CAIXABANK")
                                    .user(user)
                                    .importedAt(OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS))
                                    .build();

        Import savedImport = importRepository.save(importFile);

        // Associate generated import to each transaction and save them
        transactions.forEach(transaction ->transaction.setImportFile(savedImport));
        List<Transaction> savedTransactions = transactionRepository.saveAll(transactions);

        ruleApplicationChangeRepository.deleteByUser_Id(user.getId());

        return ImportResponseDto.from(savedImport, savedTransactions, false, warning);
    }

    @Transactional
    public ImportResponseDto applyManualRules(Long importId) {
        User user = getAuthenticatedUser();
        Import importFile = importRepository.findByIdAndUser_Id(importId, user.getId()).orElseThrow(() -> new InvalidImportException(ExceptionsImports.IMPORT_NOT_FOUND));
        List<Transaction> transactions = transactionRepository.findByImportFile_Id(importFile.getId());

        List<RuleApplicationChange> changes = applyRules(transactions, true);
        boolean canUndoRules;

        if (!changes.isEmpty()) {
            ruleApplicationChangeRepository.deleteByUser_Id(user.getId());
            ruleApplicationChangeRepository.flush();
            ruleApplicationChangeRepository.saveAll(changes);
            canUndoRules = true;
        } else {
            canUndoRules = ruleApplicationChangeRepository.existsByUser_IdAndTransaction_ImportFile_Id(user.getId(), importFile.getId());
        }

        return ImportResponseDto.from(importFile, transactions, canUndoRules, null);
    }

    @Transactional
    public ImportResponseDto undoManualRules(Long importId) {
        User user = getAuthenticatedUser();
        Import importFile = importRepository.findByIdAndUser_Id(importId, user.getId()).orElseThrow(() -> new InvalidImportException(ExceptionsImports.IMPORT_NOT_FOUND));
        List<RuleApplicationChange> changes = ruleApplicationChangeRepository.findByUser_Id(user.getId());

        if (changes.isEmpty() || changes.stream().anyMatch(change -> !Objects.equals(change.getTransaction().getImportFile().getId(), importId))) {
            throw new InvalidImportException(ExceptionsImports.NO_RULE_CHANGES);
        }

        for (RuleApplicationChange change : changes) {
            Transaction transaction = change.getTransaction();
            transaction.setCategory(change.getPreviousCategory());
            transaction.setClassificationSource(change.getPreviousClassificationSource());
        }

        ruleApplicationChangeRepository.deleteAll(changes);
        List<Transaction> transactions = transactionRepository.findByImportFile_Id(importFile.getId());

        return ImportResponseDto.from(importFile, transactions, false, null);
    }

    @Transactional
    public void updateTransactionCategory(Long transactionId, Long categoryId) {
        User user = getAuthenticatedUser();
        Transaction transaction = transactionRepository.findByIdAndImportFile_User_Id(transactionId, user.getId()).orElseThrow(() -> new InvalidImportException(ExceptionsImports.TRANSACTION_NOT_FOUND));
        Category category = categoryRepository.findByIdAndIsGlobalTrueOrIdAndUser_Id(categoryId, categoryId, user.getId()).orElseThrow(() -> new InvalidCategoryException(ExceptionsCategories.CATEGORY_NOT_FOUND));

        transaction.setCategory(category);
        
        if (category.isUncategorized()) {
            transaction.setClassificationSource(ClassificationSource.UNCATEGORIZED);
        } else {
            transaction.setClassificationSource(ClassificationSource.MANUAL);
        }

        ruleApplicationChangeRepository.deleteByUser_Id(user.getId());
    }

    @Transactional
    public void deleteImport(Long importId) {
        User user = getAuthenticatedUser();
        Import importFile = importRepository.findByIdAndUser_Id(importId, user.getId()).orElseThrow(() -> new InvalidImportException(ExceptionsImports.IMPORT_NOT_FOUND));

        ruleApplicationChangeRepository.deleteByUser_IdAndTransaction_ImportFile_Id(user.getId(), importId);
        ruleApplicationChangeRepository.flush();

        transactionRepository.deleteByImportFile_Id(importId);
        transactionRepository.flush();

        importRepository.delete(importFile);
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new InvalidImportException(ExceptionsImports.EMPTY_FILE);
        }

        if ((file.getOriginalFilename() == null) || !file.getOriginalFilename().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new InvalidImportException(ExceptionsImports.INVALID_FILE);
        }
    }

    private boolean isCsvHeader(CSVRecord csvRecord) {
        return csvRecord.size() >= 3
                && (csvRecord.get(0).trim().equalsIgnoreCase("Concepto")
                    || csvRecord.get(0).trim().equalsIgnoreCase("Concepte"))
                && (csvRecord.get(1).trim().equalsIgnoreCase("Fecha")
                    || csvRecord.get(1).trim().equalsIgnoreCase("Data")
                    || csvRecord.get(1).trim().equalsIgnoreCase("F. Operativa"))
                && (csvRecord.get(2).trim().equalsIgnoreCase("Importe")
                    || csvRecord.get(2).trim().equalsIgnoreCase("Import"));
    }

    private boolean validateCsvRow(CSVRecord csvRecord) {
        // Ignore empty rows
        if (csvRecord.stream().allMatch(StringUtils::isBlank)) {
            return false;
        }

        // Validate transaction structure
        if (csvRecord.size() < 3) {
            throw new InvalidImportException(ExceptionsImports.INVALID_FILE);
        }

        // Validate required transaction fields
        if (csvRecord.stream().limit(3).anyMatch(StringUtils::isBlank)) {
            throw new InvalidImportException(ExceptionsImports.INVALID_VALUE);
        }

        return true;
    }

    private Transaction parseTransaction(CSVRecord csvRecord, DateTimeFormatter formatter, Category uncategorized) {
        String concept = csvRecord.get(0).trim();

        if (concept.length() > Consts.MAX_STRING_LENGTH) {
            concept = concept.substring(0, Consts.MAX_STRING_LENGTH);
        }

        LocalDate date;
        BigDecimal amount;

        try {
            date = LocalDate.parse(csvRecord.get(1).trim(), formatter);
            amount = parseAmount(csvRecord.get(2));
        } catch (DateTimeParseException | NumberFormatException ex) {
            throw new InvalidImportException(ExceptionsImports.INVALID_VALUE);
        }

        if (amount.stripTrailingZeros().scale() > 2 || amount.abs().compareTo(Consts.MAX_AMOUNT) > 0) {
            throw new InvalidImportException(ExceptionsImports.INVALID_VALUE);
        }

        Transaction transaction = Transaction.createTransaction(concept, date, amount);
        transaction.setCategory(uncategorized);

        return transaction;
    }

    private BigDecimal parseAmount(String value) {
        String amount = value.trim();

        if (amount.endsWith("EUR")) {
            amount = amount.substring(0, amount.length() - 3).trim();
        }

        // Validate and normalize Spanish number format
        if (amount.matches("[+-]?(\\d+|\\d{1,3}(\\.\\d{3})+),\\d{1,2}")) {
            amount = amount.replace(".", "").replace(",", ".");
        } else if (!amount.matches("[+-]?\\d+(\\.\\d{1,2})?")) {
            throw new NumberFormatException();
        }

        return new BigDecimal(amount);
    }

    private List<RuleApplicationChange> applyRules(List<Transaction> transactions, boolean registerChanges) {
        RuleSet ruleSet = rulesService.getEnabledRules();
        List<RuleApplicationChange> changes = new ArrayList<>();

        if (ruleSet.rules().isEmpty()) {
            return changes;
        }

        for (Transaction transaction : transactions) {
            if (transaction.getClassificationSource() == ClassificationSource.MANUAL) {
                continue;
            }

            ruleEngine.findMatchingRule(transaction, ruleSet.rules(), ruleSet.conditionsByRuleId())
                        .ifPresent(rule -> applyRule(transaction, rule, registerChanges, changes));
        }

        return changes;
    }

    private void applyRule(Transaction transaction, Rule rule, boolean registerChanges, List<RuleApplicationChange> changes) {
        if (registerChanges) {
            Long previousCategoryId = transaction.getCategory() != null ? transaction.getCategory().getId() : null;

            if (Objects.equals(previousCategoryId, rule.getCategory().getId()) && transaction.getClassificationSource() == ClassificationSource.RULE) {
                return;
            }

            changes.add(RuleApplicationChange.builder()
                                            .user(transaction.getImportFile().getUser())
                                            .transaction(transaction)
                                            .previousCategory(transaction.getCategory())
                                            .previousClassificationSource(transaction.getClassificationSource())
                                            .build());
        }

        transaction.setCategory(rule.getCategory());
        transaction.setClassificationSource(ClassificationSource.RULE);
    }

    private String applyMachineLearning(List<Transaction> transactions) {
        Set<Long> selectedCategoryIds = new HashSet<>(categoriesService.getSelectedCategories());

        try {
            classificationService.classifyTransactions(transactions, selectedCategoryIds);
            return null;
        } catch (ClassificationException e) {
            log.warn("Machine Learning classification failed: {}", e.getMessage());
            return Consts.CLASSIFICATION_WARNING;
        }
    }

    private ImportResponseDto buildImportResponse(Import importFile, Long userId) {
        List<Transaction> transactions = transactionRepository.findByImportFile_Id(importFile.getId());
        boolean canUndoRules = ruleApplicationChangeRepository.existsByUser_IdAndTransaction_ImportFile_Id(userId, importFile.getId());

        return ImportResponseDto.from(importFile, transactions, canUndoRules, null);
    }

    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        return usersService.findByUsername(username).orElseThrow(() -> new UserNotFoundException(ExceptionsUsers.USER_NOT_FOUND));
    }
}
