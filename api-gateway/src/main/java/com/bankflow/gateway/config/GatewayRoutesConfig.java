package com.bankflow.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator bankFlowRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth-service", r -> r
                        .path("/api/auth/**")
                        .uri("lb://AUTH-SERVICE"))
                .route("customer-service", r -> r
                        .path("/api/customers/**", "/api/kyc/**")
                        .uri("lb://CUSTOMER-SERVICE"))
                .route("core-banking-service", r -> r
                        .path("/api/accounts/**", "/api/transfers/**", "/api/ledger/**")
                        .uri("lb://CORE-BANKING-SERVICE"))
                // Only expose analyst/read fraud endpoints publicly; keep /api/fraud/evaluate internal-only
                .route("fraud-detection-service", r -> r
                        .path(
                                "/api/fraud/evaluations/**",
                                "/api/fraud/alerts/**",
                                "/api/fraud/rules/**",
                                "/api/fraud/blocklist/**"
                        )
                        .uri("lb://FRAUD-DETECTION-SERVICE"))
                .build();
    }
}
