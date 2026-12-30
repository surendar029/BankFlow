package com.bankflow.customer.service;

import com.bankflow.customer.dto.request.KycRequest;
import com.bankflow.customer.dto.response.KycResponse;

import java.util.List;

public interface KycService {

    KycResponse submitKyc(Long userId, KycRequest request);

    KycResponse getMyKyc(Long userId);

    List<KycResponse> getPendingKycs();

    KycResponse approveKyc(Long kycId, Long adminUserId);

    KycResponse rejectKyc(Long kycId, Long adminUserId);
}
