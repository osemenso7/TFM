package com.finantialWeb.FinantialWeb;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.math.BigDecimal;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import com.finantialWeb.FinantialWeb.module_classification.client.ClassificationClient;
import com.finantialWeb.FinantialWeb.module_classification.client.model.PredictionRequestDto;
import com.finantialWeb.FinantialWeb.module_classification.client.model.PredictionResponseDto;
import com.finantialWeb.FinantialWeb.module_classification.client.model.TransactionInputDto;
import com.finantialWeb.FinantialWeb.module_classification.utils.exceptions.ClassificationException;

class ClassificationClientTest {

    private static final String API_URL = "http://localhost:8000";
    private static final String PREDICT_URL = API_URL + "/predict";

    private MockRestServiceServer server;
    private ClassificationClient classificationClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(API_URL);
        server = MockRestServiceServer.bindTo(builder).build();
        classificationClient = new ClassificationClient(builder.build());
    }

    @AfterEach
    void verifyServer() {
        server.verify();
    }

    private PredictionRequestDto createRequest() {
        return new PredictionRequestDto(List.of(new TransactionInputDto(
                                                    "COMPRA MERCADONA",
                                                    new BigDecimal("-45.50"),
                                                    LocalDate.of(2026, 12, 5))
                                                )
                                        );
    }

    @Test
    void predictReturnsValidResponse() {
        server.expect(requestTo(PREDICT_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {
                            "transactions": [
                                {
                                    "concept": "COMPRA MERCADONA",
                                    "amount": -45.50,
                                    "date": "2026-12-05"
                                }
                            ]
                        }
                        """))
                .andRespond(withSuccess("""
                        {
                            "predictions": [
                                {
                                    "category": "Alimentación",
                                    "confidence": 0.95
                                }
                            ]
                        }
                        """, MediaType.APPLICATION_JSON));

        PredictionResponseDto response = classificationClient.predict(createRequest());

        assertEquals(1, response.getPredictions().size());
        assertEquals("Alimentación", response.getPredictions().getFirst().getCategory());
        assertEquals(0.95, response.getPredictions().getFirst().getConfidence());
    }

    @Test
    void predictThrowsExceptionWhenApiIsUnavailable() {
        server.expect(requestTo(PREDICT_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withException(new ConnectException("Connection refused")));

        PredictionRequestDto request = createRequest();
        ClassificationException exception = assertThrows(ClassificationException.class, () -> classificationClient.predict(request));

        assertEquals("Error communicating with the classification API", exception.getMessage());
        assertInstanceOf(ResourceAccessException.class, exception.getCause());
        assertInstanceOf(ConnectException.class, exception.getCause().getCause());
    }

    @Test
    void predictThrowsExceptionOnTimeout() {
        server.expect(requestTo(PREDICT_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withException(new SocketTimeoutException("Read timed out")));

        PredictionRequestDto request = createRequest();
        ClassificationException exception = assertThrows(ClassificationException.class, () -> classificationClient.predict(request));

        assertEquals("Error communicating with the classification API", exception.getMessage());
        assertInstanceOf(ResourceAccessException.class, exception.getCause());
        assertInstanceOf(SocketTimeoutException.class, exception.getCause().getCause());
    }

    @ParameterizedTest
    @ValueSource(ints = {400, 422, 500, 503})
    void predictThrowsExceptionOnHttpError(int statusCode) {
        server.expect(requestTo(PREDICT_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatusCode.valueOf(statusCode)));

        PredictionRequestDto request = createRequest();
        ClassificationException exception = assertThrows(ClassificationException.class, () -> classificationClient.predict(request));

        assertEquals("Error communicating with the classification API", exception.getMessage());
    }

    @Test
    void predictThrowsExceptionOnEmptyResponse() {
        server.expect(requestTo(PREDICT_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withNoContent());

        PredictionRequestDto request = createRequest();
        ClassificationException exception = assertThrows(ClassificationException.class, () -> classificationClient.predict(request));

        assertEquals("Invalid classification response", exception.getMessage());
    }

    @Test
    void predictThrowsExceptionOnInvalidJson() {
        server.expect(requestTo(PREDICT_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"predictions\": [",MediaType.APPLICATION_JSON));

        PredictionRequestDto request = createRequest();
        ClassificationException exception = assertThrows(ClassificationException.class, () -> classificationClient.predict(request));

        assertEquals("Error communicating with the classification API", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"predictions\": null}", "null"})
    void predictThrowsExceptionOnInvalidPredictions(String responseBody) {
        server.expect(requestTo(PREDICT_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));

        PredictionRequestDto request = createRequest();
        ClassificationException exception = assertThrows(ClassificationException.class, () -> classificationClient.predict(request));

        assertEquals("Invalid classification response", exception.getMessage());
    }

    @Test
    void predictThrowsExceptionOnNullPrediction() {
        server.expect(requestTo(PREDICT_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {
                            "predictions": [null]
                        }
                        """, MediaType.APPLICATION_JSON));

        PredictionRequestDto request = createRequest();
        ClassificationException exception = assertThrows(ClassificationException.class, () -> classificationClient.predict(request));

        assertEquals("Invalid prediction category", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"null", "\"\"", "\"   \""})
    void predictThrowsExceptionOnInvalidCategory(String category) {
        String responseBody = """
                {
                    "predictions": [
                        {
                            "category": %s,
                            "confidence": 0.95
                        }
                    ]
                }
                """.formatted(category);

        server.expect(requestTo(PREDICT_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));

        PredictionRequestDto request = createRequest();
        ClassificationException exception = assertThrows(ClassificationException.class, () -> classificationClient.predict(request));

        assertEquals("Invalid prediction category", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"null", "-0.01", "1.01", "\"NaN\"", "\"Infinity\"", "\"-Infinity\""})
    void predictThrowsExceptionOnInvalidConfidence(String confidence) {
        String responseBody = """
                {
                    "predictions": [
                        {
                            "category": "Alimentación",
                            "confidence": %s
                        }
                    ]
                }
                """.formatted(confidence);

        server.expect(requestTo(PREDICT_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));

        PredictionRequestDto request = createRequest();
        assertThrows(ClassificationException.class, () -> classificationClient.predict(request));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0})
    void predictAcceptsConfidenceLimits(double confidence) {
        String responseBody = """
                {
                    "predictions": [
                        {
                            "category": "Alimentación",
                            "confidence": %s
                        }
                    ]
                }
                """.formatted(confidence);

        server.expect(requestTo(PREDICT_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));

        PredictionResponseDto response = classificationClient.predict(createRequest());

        assertEquals(1, response.getPredictions().size());
        assertEquals(confidence, response.getPredictions().getFirst().getConfidence());
    }
}