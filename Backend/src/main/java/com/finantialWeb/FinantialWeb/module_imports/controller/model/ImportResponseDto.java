package com.finantialWeb.FinantialWeb.module_imports.controller.model;

import java.util.List;

import com.finantialWeb.FinantialWeb.module_imports.data.model.Import;
import com.finantialWeb.FinantialWeb.module_imports.data.model.Transaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImportResponseDto {

    private Long id;
    private String filename;
    private List<TransactionResponseDto> transactions;
    private boolean canUndoRules;
    private String warning;

    public static ImportResponseDto from(Import importFile, List<Transaction> transactions, boolean canUndoRules, String warning) {

        return ImportResponseDto.builder()
                                    .id(importFile.getId())
                                    .filename(importFile.getFilename())
                                    .transactions(transactions.stream().map(TransactionResponseDto::from).toList())
                                    .canUndoRules(canUndoRules)
                                    .warning(warning)
                                    .build();
    }
}