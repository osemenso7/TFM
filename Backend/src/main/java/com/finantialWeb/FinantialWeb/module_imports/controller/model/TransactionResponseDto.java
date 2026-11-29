package com.finantialWeb.FinantialWeb.module_imports.controller.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.finantialWeb.FinantialWeb.module_imports.data.model.Transaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionResponseDto {

    private Long id;
    private String concept;
    private LocalDate date;
    private BigDecimal amount;
    private Long categoryId;

    public static TransactionResponseDto from(Transaction transaction) {
        return TransactionResponseDto.builder()
                                        .id(transaction.getId())
                                        .concept(transaction.getConcept())
                                        .date(transaction.getDate())
                                        .amount(transaction.getAmount())
                                        .categoryId(transaction.getCategory() != null ? transaction.getCategory().getId() : null)
                                        .build();
    }
}