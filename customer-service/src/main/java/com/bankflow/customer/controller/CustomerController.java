package com.bankflow.customer.controller;

import com.bankflow.customer.dto.request.LegalCustomerRequest;
import com.bankflow.customer.dto.request.NaturalCustomerRequest;
import com.bankflow.customer.dto.response.CustomerResponse;
import com.bankflow.customer.security.AuthenticatedUser;
import com.bankflow.customer.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/natural")
    public ResponseEntity<CustomerResponse> createNatural(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody NaturalCustomerRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.createNatural(user.userId(), user.email(), request));
    }

    @PutMapping("/natural")
    public ResponseEntity<CustomerResponse> updateNatural(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody NaturalCustomerRequest request
    ) {
        return ResponseEntity.ok(customerService.updateNatural(user.userId(), request));
    }

    @PostMapping("/legal")
    public ResponseEntity<CustomerResponse> createLegal(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody LegalCustomerRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.createLegal(user.userId(), user.email(), request));
    }

    @PutMapping("/legal")
    public ResponseEntity<CustomerResponse> updateLegal(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody LegalCustomerRequest request
    ) {
        return ResponseEntity.ok(customerService.updateLegal(user.userId(), request));
    }

    @GetMapping("/me")
    public ResponseEntity<CustomerResponse> getMyProfile(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(customerService.getMyProfile(user.userId()));
    }

    @GetMapping("/admin/{customerId}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long customerId) {
        return ResponseEntity.ok(customerService.getCustomerById(customerId));
    }
}
