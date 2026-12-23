package com.finantialWeb.FinantialWeb.module_imports.parser;

import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.finantialWeb.FinantialWeb.module_imports.data.model.Transaction;
import com.finantialWeb.FinantialWeb.module_imports.utils.Consts;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.ExceptionsImports;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.InvalidImportException;

import io.micrometer.common.util.StringUtils;

@Component
public class CaixaBankImportParser implements BankImportParser {

    @Override
    public String getBank() {
        return "CAIXABANK";
    }

    @Override
    public List<Transaction> parse(MultipartFile file) throws IOException {
        validateFile(file, ".csv");

        List<Transaction> transactions = new ArrayList<>();

        try (
            InputStreamReader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
            CSVParser parser = CSVFormat.DEFAULT.builder().setDelimiter(';').get().parse(reader)
            )
        {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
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

                    transactions.add(parseTransaction(csvRecord, formatter));
                }
            }

            if (!headersFound) {
                throw new InvalidImportException(ExceptionsImports.INVALID_HEADERS);
            }
        }

        if (transactions.isEmpty()) {
            throw new InvalidImportException(ExceptionsImports.EMPTY_FILE);
        }

        return transactions;
    }

    private boolean isCsvHeader(CSVRecord csvRecord) {
        return csvRecord.size() >= 3
                && (csvRecord.get(0).trim().equalsIgnoreCase("Concepto")
                    || csvRecord.get(0).trim().equalsIgnoreCase("Concepte")
                    || csvRecord.get(0).trim().equalsIgnoreCase("Concept"))
                && (csvRecord.get(1).trim().equalsIgnoreCase("Fecha")
                    || csvRecord.get(1).trim().equalsIgnoreCase("Data")
                    || csvRecord.get(1).trim().equalsIgnoreCase("Date"))
                && (csvRecord.get(2).trim().equalsIgnoreCase("Importe")
                    || csvRecord.get(2).trim().equalsIgnoreCase("Import")
                    || csvRecord.get(2).trim().equalsIgnoreCase("Amount"));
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

    private Transaction parseTransaction(CSVRecord csvRecord, DateTimeFormatter formatter) {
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

        return Transaction.createTransaction(concept, date, amount);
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
}