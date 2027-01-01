package com.bankflow.corebanking.client;

import com.bankflow.corebanking.exception.ForbiddenException;
import com.bankflow.corebanking.exception.ServiceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.time.Instant;

@Component
public class FraudDetectionClient {

    private static final Logger log = LoggerFactory.getLogger(FraudDetectionClient.class);

    private final RestClient restClient;
    private final String serviceKey;
    private final boolean failClosed;

    public FraudDetectionClient(
            RestClient.Builder restClientBuilder,
            @Value("${fraud.base-url:http://FRAUD-DETECTION-SERVICE}") String baseUrl,
            @Value("${fraud.service-key}") String serviceKey,
            @Value("${fraud.fail-closed:true}") boolean failClosed
    ) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.serviceKey = serviceKey;
        this.failClosed = failClosed;
    }

    public void evaluateOrThrow(FraudCheckRequest request) {
        FraudCheckResponse response;
        try {
            response = restClient.post()
                    .uri("/api/fraud/evaluate")
                    .header("X-Service-Key", serviceKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(FraudCheckResponse.class);
        } catch (RestClientException ex) {
            if (failClosed) {
                log.error("Fraud check failed (fail-closed): {}", ex.getMessage());
                throw new ServiceUnavailableException("Fraud detection service is temporarily unavailable");
            }
            log.warn("Fraud check failed (fail-open, allowing transfer): {}", ex.getMessage());
            return;
        }

        if (response == null) {
            if (failClosed) {
                throw new ServiceUnavailableException("Empty response from fraud detection service");
            }
            log.warn("Empty fraud response (fail-open, allowing transfer)");
            return;
        }

        if ("BLOCK".equalsIgnoreCase(response.decision())) {
            String reason = response.reasons() != null && !response.reasons().isBlank()
                    ? response.reasons()
                    : "Transfer blocked by fraud controls";
            throw new ForbiddenException(reason);
        }

        if ("FLAG".equalsIgnoreCase(response.decision())) {
            log.warn("Transfer flagged by fraud service (score={}, key={}): {}",
                    response.riskScore(), request.idempotencyKey(), response.reasons());
        }
    }

    public record FraudCheckRequest(
            String idempotencyKey,
            Long customerId,
            String customerType,
            Instant userCreatedAt,
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount,
            String currency,
            String transactionType,
            String ipAddress
    ) {
    }

    public record FraudCheckResponse(
            Long evaluationId,
            int riskScore,
            String decision,
            String reasons
    ) {
    }
}
