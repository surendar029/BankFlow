package com.bankflow.customer.controller;

import com.bankflow.customer.dto.request.KycRequest;
import com.bankflow.customer.dto.response.KycResponse;
import com.bankflow.customer.service.KycService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody KycRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(kycService.submitKyc(userId, request));
    }

    @GetMapping("/me")
    public ResponseEntity<KycResponse> getMyKyc(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(kycService.getMyKyc(userId));
    }

    @GetMapping("/admin/pending")
    public ResponseEntity<List<KycResponse>> getPendingKycs() {
        return ResponseEntity.ok(kycService.getPendingKycs());
    }

    @PutMapping("/admin/{kycId}/approve")
    public ResponseEntity<KycResponse> approveKyc(
            @PathVariable Long kycId,
            @RequestHeader("X-User-Id") Long adminUserId
    ) {
        return ResponseEntity.ok(kycService.approveKyc(kycId, adminUserId));
    }

    @PutMapping("/admin/{kycId}/reject")
    public ResponseEntity<KycResponse> rejectKyc(
            @PathVariable Long kycId,
            @RequestHeader("X-User-Id") Long adminUserId
    ) {
        return ResponseEntity.ok(kycService.rejectKyc(kycId, adminUserId));
    }
}
