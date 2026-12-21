package com.finantialWeb.FinantialWeb.module_classification.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.finantialWeb.FinantialWeb.module_classification.client.model.PredictionOutputDto;
import com.finantialWeb.FinantialWeb.module_classification.client.model.PredictionRequestDto;
import com.finantialWeb.FinantialWeb.module_classification.client.model.PredictionResponseDto;
import com.finantialWeb.FinantialWeb.module_classification.utils.exceptions.ClassificationException;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ClassificationClient {

    private final RestClient classificationRestClient;

    public PredictionResponseDto predict(PredictionRequestDto predictionRequestDto) {
        PredictionResponseDto response;

        try {
            response = classificationRestClient.post().uri("/predict").body(predictionRequestDto).retrieve().body(PredictionResponseDto.class);
        } catch (RestClientException e) {
            throw new ClassificationException("Error communicating with the classification API", e);
        }

        validateResponse(response);

        return response;
    }

    private void validateResponse(PredictionResponseDto predictionResponseDto) {
        if (predictionResponseDto == null || predictionResponseDto.getPredictions() == null) {
            throw new ClassificationException("Invalid classification response");
        }

        for (PredictionOutputDto prediction : predictionResponseDto.getPredictions()) {
            if (prediction == null || prediction.getCategory() == null || prediction.getCategory().isBlank()) {
                throw new ClassificationException("Invalid prediction category");
            }

            Double confidence = prediction.getConfidence();

            if (confidence == null || !Double.isFinite(confidence) || confidence < 0.0 || confidence > 1.0) {
                throw new ClassificationException("Invalid prediction confidence");
            }
        }
    }
}