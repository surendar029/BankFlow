package com.bankflow.corebanking.client;

import com.bankflow.corebanking.exception.BadRequestException;
import com.bankflow.corebanking.exception.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class CustomerServiceClient {

    private final RestClient restClient;
    private final boolean verifyKyc;

    public CustomerServiceClient(
            RestClient.Builder restClientBuilder,
            @Value("${customer.base-url:http://CUSTOMER-SERVICE}") String baseUrl,
            @Value("${customer.verify-kyc-on-account-open:true}") boolean verifyKyc
    ) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.verifyKyc = verifyKyc;
    }

    public void verifyCustomerKyc(String authorizationHeader) {
        if (!verifyKyc) {
            return;
        }
        CustomerProfileResponse profile;
        try {
            profile = restClient.get()
                    .uri("/api/customers/me")
                    .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                    .retrieve()
                    .body(CustomerProfileResponse.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new BadRequestException("Customer profile must be created before opening an account");
        } catch (RestClientException ex) {
            throw new ServiceUnavailableException("Customer service is temporarily unavailable");
        }

        if (profile == null) {
            throw new BadRequestException("Customer profile not found");
        }
        if (!"ACTIVE".equalsIgnoreCase(profile.customerStatus())) {
            throw new BadRequestException("Customer profile is not active");
        }
        if (!"VERIFIED".equalsIgnoreCase(profile.kycStatus())) {
            throw new BadRequestException("KYC must be VERIFIED before opening an account (current: " + profile.kycStatus() + ")");
        }
    }

    public record CustomerProfileResponse(
            Long id,
            Long userId,
            String customerType,
            String kycStatus,
            String customerStatus
    ) {
    }
}
