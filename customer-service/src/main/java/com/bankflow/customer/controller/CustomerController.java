package com.bankflow.customer.controller;

import com.bankflow.customer.dto.request.LegalCustomerRequest;
import com.bankflow.customer.dto.request.NaturalCustomerRequest;
import com.bankflow.customer.dto.response.CustomerResponse;
import com.bankflow.customer.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-User-Email") String email,
            @Valid @RequestBody NaturalCustomerRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.createNatural(userId, email, request));
    }

    @PutMapping("/natural")
    public ResponseEntity<CustomerResponse> updateNatural(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody NaturalCustomerRequest request
    ) {
        return ResponseEntity.ok(customerService.updateNatural(userId, request));
    }

    @PostMapping("/legal")
    public ResponseEntity<CustomerResponse> createLegal(
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-User-Email") String email,
            @Valid @RequestBody LegalCustomerRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.createLegal(userId, email, request));
    }

    @PutMapping("/legal")
    public ResponseEntity<CustomerResponse> updateLegal(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody LegalCustomerRequest request
    ) {
        return ResponseEntity.ok(customerService.updateLegal(userId, request));
    }

    @GetMapping("/me")
    public ResponseEntity<CustomerResponse> getMyProfile(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(customerService.getMyProfile(userId));
    }

    @GetMapping("/admin/{customerId}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long customerId) {
        return ResponseEntity.ok(customerService.getCustomerById(customerId));
    }
}
