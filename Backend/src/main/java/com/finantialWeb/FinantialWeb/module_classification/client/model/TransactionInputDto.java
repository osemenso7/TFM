package com.finantialWeb.FinantialWeb.module_classification.client.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionInputDto {

    private String concept;
    private BigDecimal amount;
    private LocalDate date;
}