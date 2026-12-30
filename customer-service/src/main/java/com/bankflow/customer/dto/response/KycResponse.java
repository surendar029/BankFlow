package com.bankflow.customer.dto.response;

import com.bankflow.customer.entity.KycDetails;
import com.bankflow.customer.enums.IdDocumentType;
import com.bankflow.customer.enums.KycStatus;

import java.time.LocalDate;

public record KycResponse(
        Long id,
        Long customerId,
        IdDocumentType idType,
        String idNumber,
        LocalDate expiryDate,
        KycStatus status
) {
    public static KycResponse from(KycDetails kyc) {
        return new KycResponse(
                kyc.getId(),
                kyc.getCustomer().getId(),
                kyc.getIdType(),
                kyc.getIdNumber(),
                kyc.getExpiryDate(),
                kyc.getStatus()
        );
    }
}
