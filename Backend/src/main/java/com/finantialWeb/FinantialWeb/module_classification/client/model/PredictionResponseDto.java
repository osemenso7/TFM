package com.finantialWeb.FinantialWeb.module_classification.client.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PredictionResponseDto {

    private List<PredictionOutputDto> predictions;
}