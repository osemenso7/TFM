package com.finantialWeb.FinantialWeb.module_classification.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class ClassificationConfig {

    @Value("${classification.api.url}")
    private String apiUrl;

    @Value("${classification.api.connect-timeout}")
    private int connectTimeout;

    @Value("${classification.api.read-timeout}")
    private int readTimeout;

    @Bean
    public RestClient classificationRestClient() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);

        return RestClient.builder()
                            .baseUrl(apiUrl)
                            .requestFactory(requestFactory)
                            .build();
    }
}