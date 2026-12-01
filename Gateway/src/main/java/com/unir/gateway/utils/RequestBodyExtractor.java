package com.unir.gateway.utils;

import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.unir.gateway.model.GatewayRequest;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

/**
 * This class is responsible for extracting the body of the request and converting it into a GatewayRequest object.
 * It uses the ObjectMapper to convert the raw request body into a GatewayRequest object.
 * It also sets the headers of the request, removing the Content-Length header and setting the Transfer-Encoding header to "chunked".
 */
@Component
@RequiredArgsConstructor
public class RequestBodyExtractor {

    private final ObjectMapper objectMapper;

    /**
     * This method extracts the body of the request and converts it into a GatewayRequest object.
     * It first reads the contents of the DataBuffer into a byte array.
     * The byte array is then converted into a GatewayRequest object using the ObjectMapper.
     * The headers of the request are then set, removing the Content-Length header
     * and setting the Transfer-Encoding header to "chunked".
     * The DataBuffer is always released in a finally block to prevent memory leaks.
     *
     * @param exchange the current server web exchange
     * @param buffer the data buffer containing the body of the request
     * @return a GatewayRequest object representing the request
     */
    public GatewayRequest getRequest(ServerWebExchange exchange, DataBuffer buffer) {

        try {
            byte[] bytes = new byte[buffer.readableByteCount()];
            buffer.read(bytes);

            GatewayRequest request = objectMapper.readValue(bytes, GatewayRequest.class);
            request.setExchange(exchange);

            HttpHeaders headers = new HttpHeaders();
            headers.putAll(exchange.getRequest().getHeaders());
            headers.remove(HttpHeaders.CONTENT_LENGTH);
            headers.set(HttpHeaders.TRANSFER_ENCODING, "chunked");
            request.setHeaders(headers);

            return request;

        } finally {
            DataBufferUtils.release(buffer);
        }
    }
}