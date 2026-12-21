package com.finantialWeb.FinantialWeb.module_classification.client.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PredictionOutputDto {

    private String category;
    private Double confidence;
}