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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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
import com.finantialWeb.FinantialWeb.module_categories.utils.exceptions.ExceptionsCategories;
import com.finantialWeb.FinantialWeb.module_categories.utils.exceptions.InvalidCategoryException;
import com.finantialWeb.FinantialWeb.module_imports.controller.model.ImportResponseDto;
import com.finantialWeb.FinantialWeb.module_imports.data.ImportJpaRepository;
import com.finantialWeb.FinantialWeb.module_imports.data.TransactionJpaRepository;
import com.finantialWeb.FinantialWeb.module_imports.data.model.ClassificationSource;
import com.finantialWeb.FinantialWeb.module_imports.data.model.Import;
import com.finantialWeb.FinantialWeb.module_imports.data.model.Transaction;
import com.finantialWeb.FinantialWeb.module_imports.utils.Consts;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.ExceptionsImports;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.InvalidImportException;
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
    private final CategoryJpaRepository categoryRepository;
    private final RulesService rulesService;
    private final RuleEngine ruleEngine;

    @Transactional(readOnly = true)
    public ImportResponseDto getLatestImport() {
        User user = getAuthenticatedUser();
        Import importFile = importRepository.findFirstByUser_IdOrderByImportedAtDescIdDesc(user.getId()).orElse(null);

        if (importFile == null) {
            return null;
        }

        List<Transaction> transactions = transactionRepository.findByImportFile_Id(importFile.getId());

        return ImportResponseDto.from(importFile, transactions);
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

            for (CSVRecord csvRecord : parser) {

                if (!validateCsvRow(csvRecord)) {
                    continue;
                }

                if (transactions.size() >= Consts.MAX_TRANSACTIONS) {
                    throw new InvalidImportException(ExceptionsImports.INVALID_FILE);
                }

                String concept = csvRecord.get(0).trim();

                if (concept.length() > Consts.MAX_STRING_LENGTH) {
                    concept = concept.substring(0, Consts.MAX_STRING_LENGTH);
                }

                LocalDate date;
                BigDecimal amount;

                try {
                    date = LocalDate.parse(csvRecord.get(1).trim(), formatter);
                    amount = new BigDecimal(csvRecord.get(2).trim());
                } catch (DateTimeParseException | NumberFormatException ex) {
                    throw new InvalidImportException(ExceptionsImports.INVALID_VALUE);
                }

                if (amount.stripTrailingZeros().scale() > 2 || amount.abs().compareTo(Consts.MAX_AMOUNT) > 0) {
                    throw new InvalidImportException(ExceptionsImports.INVALID_VALUE);
                }

                Transaction transaction = Transaction.createTransaction(concept, date, amount);
                transaction.setCategory(uncategorized);
                transactions.add(transaction);
            }
        }

        if (transactions.isEmpty()) {
            throw new InvalidImportException(ExceptionsImports.EMPTY_FILE);
        }

        applyRules(transactions);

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

        return ImportResponseDto.from(savedImport, savedTransactions);
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new InvalidImportException(ExceptionsImports.EMPTY_FILE);
        }

        if ((file.getOriginalFilename() == null) || !file.getOriginalFilename().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new InvalidImportException(ExceptionsImports.INVALID_FILE);
        }
    }

    private boolean validateCsvRow(CSVRecord csvRecord) {
        long csvRow = csvRecord.getRecordNumber();

        // Ignore metadata rows
        if (csvRow < 3) {
            return false;
        }

        // Validate headers
        if (csvRow == 3) {
            if (csvRecord.size() < 3
                    || !csvRecord.get(0).trim().equalsIgnoreCase("Concepto")
                    || !csvRecord.get(1).trim().equalsIgnoreCase("Fecha")
                    || !csvRecord.get(2).trim().equalsIgnoreCase("Importe")) {

                throw new InvalidImportException(ExceptionsImports.INVALID_HEADERS);
            }

            return false;
        }

        // Ignore empty rows
        if (csvRecord.stream().allMatch(StringUtils::isBlank)) {
            return false;
        }

        // Validate transaction structure
        if (csvRecord.size() < 3) {
            throw new InvalidImportException(ExceptionsImports.INVALID_FILE);
        }

        return true;
    }

    private void applyRules(List<Transaction> transactions) {
        RuleSet ruleSet = rulesService.getEnabledRules();

        if (ruleSet.rules().isEmpty()) {
            return;
        }

        for (Transaction transaction : transactions) {
            if (transaction.getClassificationSource() == ClassificationSource.MANUAL) {
                continue;
            }

            ruleEngine.findMatchingRule(transaction, ruleSet.rules(), ruleSet.conditionsByRuleId())
                        .ifPresent(rule -> {
                            transaction.setCategory(rule.getCategory());
                            transaction.setClassificationSource(ClassificationSource.RULE);
                        });
        }
    }

    @Transactional
    public void updateTransactionCategory(Long transactionId, Long categoryId) {
        User user = getAuthenticatedUser();
        Transaction transaction = transactionRepository.findByIdAndImportFile_User_Id(transactionId, user.getId()).orElseThrow(() -> new InvalidImportException(ExceptionsImports.TRANSACTION_NOT_FOUND));
        Category category = categoryRepository.findByIdAndIsGlobalTrueOrIdAndUser_Id(categoryId, categoryId, user.getId()).orElseThrow(() -> new InvalidCategoryException(ExceptionsCategories.CATEGORY_NOT_FOUND));

        transaction.setCategory(category);
        transaction.setClassificationSource(ClassificationSource.MANUAL);
    }

    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        return usersService.findByUsername(username).orElseThrow(() -> new UserNotFoundException(ExceptionsUsers.USER_NOT_FOUND));
    }
}
