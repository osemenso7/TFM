package com.finantialWeb.FinantialWeb.module_imports.service;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;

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
import com.finantialWeb.FinantialWeb.module_imports.parser.BankImportParser;
import com.finantialWeb.FinantialWeb.module_imports.utils.Consts;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.ExceptionsImports;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.InvalidImportException;
import com.finantialWeb.FinantialWeb.module_rules.data.model.Rule;
import com.finantialWeb.FinantialWeb.module_rules.service.RuleEngine;
import com.finantialWeb.FinantialWeb.module_rules.service.RulesService;
import com.finantialWeb.FinantialWeb.module_rules.service.model.RuleSet;
import com.finantialWeb.FinantialWeb.module_users.data.model.User;
import com.finantialWeb.FinantialWeb.module_users.service.UsersService;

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
    private final List<BankImportParser> bankImportParsers;

    @Transactional(readOnly = true)
    public List<ImportSummaryDto> getAllImports() {
        User user = usersService.getAuthenticatedUser();

        return importRepository.findByUser_IdOrderByImportedAtDescIdDesc(user.getId())
                                    .stream()
                                    .map(ImportSummaryDto::from)
                                    .toList();
    }

    @Transactional(readOnly = true)
    public ImportResponseDto getLatestImport() {
        User user = usersService.getAuthenticatedUser();
        Import importFile = importRepository.findFirstByUser_IdOrderByImportedAtDescIdDesc(user.getId()).orElse(null);

        if (importFile == null) {
            return null;
        }

        return buildImportResponse(importFile, user.getId());
    }

    @Transactional(readOnly = true)
    public ImportResponseDto getImport(Long importId) {
        validateImportId(importId);

        User user = usersService.getAuthenticatedUser();
        Import importFile = importRepository.findByIdAndUser_Id(importId, user.getId()).orElseThrow(() -> new InvalidImportException(ExceptionsImports.IMPORT_NOT_FOUND));

        return buildImportResponse(importFile, user.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public ImportResponseDto importFile(MultipartFile file, String bank) throws IOException {
        User user = usersService.getAuthenticatedUser();
        BankImportParser parser = getBankImportParser(bank);
        List<Transaction> transactions = parser.parse(file);
        Category uncategorized = categoryRepository.findByNameAndIsGlobalTrue(Consts.UNCATEGORIZED).orElseThrow();

        transactions.forEach(transaction -> transaction.setCategory(uncategorized));
        applyRules(transactions, false);
        String warning = applyMachineLearning(transactions);

        String filename = file.getOriginalFilename();
        int extensionIndex = filename.lastIndexOf('.');

        if (extensionIndex > 0) {
            filename = filename.substring(0, extensionIndex);
        }

        if (filename.length() > Consts.MAX_STRING_LENGTH) {
            filename = filename.substring(0, Consts.MAX_STRING_LENGTH);
        }

        Import importFile = Import.builder()
                                    .filename(filename)
                                    .bank(parser.getBank())
                                    .user(user)
                                    .importedAt(OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS))
                                    .build();

        Import savedImport = importRepository.save(importFile);

        // Associate generated import to each transaction and save them
        transactions.forEach(transaction -> transaction.setImportFile(savedImport));
        List<Transaction> savedTransactions = transactionRepository.saveAll(transactions);

        ruleApplicationChangeRepository.deleteByUser_Id(user.getId());

        return ImportResponseDto.from(savedImport, savedTransactions, false, warning);
    }

    @Transactional
    public ImportResponseDto applyManualRules(Long importId) {
        validateImportId(importId);

        User user = usersService.getAuthenticatedUser();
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
        validateImportId(importId);

        User user = usersService.getAuthenticatedUser();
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
        if (transactionId == null || transactionId <= 0) {
            throw new InvalidImportException(ExceptionsImports.TRANSACTION_NOT_FOUND);
        }

        if (categoryId == null || categoryId <= 0) {
            throw new InvalidCategoryException(ExceptionsCategories.CATEGORY_NOT_FOUND);
        }

        User user = usersService.getAuthenticatedUser();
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
        validateImportId(importId);

        User user = usersService.getAuthenticatedUser();
        Import importFile = importRepository.findByIdAndUser_Id(importId, user.getId()).orElseThrow(() -> new InvalidImportException(ExceptionsImports.IMPORT_NOT_FOUND));

        ruleApplicationChangeRepository.deleteByUser_IdAndTransaction_ImportFile_Id(user.getId(), importId);
        ruleApplicationChangeRepository.flush();

        transactionRepository.deleteByImportFile_Id(importId);
        transactionRepository.flush();

        importRepository.delete(importFile);
    }

    private BankImportParser getBankImportParser(String bank) {
        return bankImportParsers.stream()
                                    .filter(parser -> parser.getBank().equalsIgnoreCase(bank))
                                    .findFirst().orElseThrow(() -> new InvalidImportException(ExceptionsImports.UNSUPPORTED_BANK));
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

    private void validateImportId(Long importId) {
        if (importId == null || importId <= 0) {
            throw new InvalidImportException(ExceptionsImports.IMPORT_NOT_FOUND);
        }
    }
}
