package com.finantialWeb.FinantialWeb.module_imports.parser;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import org.springframework.web.multipart.MultipartFile;

import com.finantialWeb.FinantialWeb.module_imports.data.model.Transaction;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.ExceptionsImports;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.InvalidImportException;

public interface BankImportParser {

    String getBank();

    List<Transaction> parse(MultipartFile file) throws IOException;

    default void validateFile(MultipartFile file, String extension) {
        if (file == null) {
            throw new InvalidImportException(ExceptionsImports.INVALID_FILE);
        }

        if (file.isEmpty()) {
            throw new InvalidImportException(ExceptionsImports.EMPTY_FILE);
        }

        if (file.getOriginalFilename() == null || !file.getOriginalFilename().toLowerCase(Locale.ROOT).endsWith(extension)) {
            throw new InvalidImportException(ExceptionsImports.INVALID_FILE);
        }
    }
}