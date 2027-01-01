package com.bankflow.customer.controller;

import com.bankflow.customer.dto.request.KycRequest;
import com.bankflow.customer.dto.response.KycResponse;
import com.bankflow.customer.security.AuthenticatedUser;
import com.bankflow.customer.service.KycService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/kyc")
public class KycController {

    private final KycService kycService;

    public KycController(KycService kycService) {
        this.kycService = kycService;
    }

    @PostMapping
    public ResponseEntity<KycResponse> submitKyc(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody KycRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(kycService.submitKyc(user.userId(), request));
    }

    @GetMapping("/me")
    public ResponseEntity<KycResponse> getMyKyc(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(kycService.getMyKyc(user.userId()));
    }

    @GetMapping("/admin/pending")
    public ResponseEntity<List<KycResponse>> getPendingKycs() {
        return ResponseEntity.ok(kycService.getPendingKycs());
    }

    @PutMapping("/admin/{kycId}/approve")
    public ResponseEntity<KycResponse> approveKyc(
            @PathVariable Long kycId,
            @AuthenticationPrincipal AuthenticatedUser admin
    ) {
        return ResponseEntity.ok(kycService.approveKyc(kycId, admin.userId()));
    }

    @PutMapping("/admin/{kycId}/reject")
    public ResponseEntity<KycResponse> rejectKyc(
            @PathVariable Long kycId,
            @AuthenticationPrincipal AuthenticatedUser admin
    ) {
        return ResponseEntity.ok(kycService.rejectKyc(kycId, admin.userId()));
    }
}
