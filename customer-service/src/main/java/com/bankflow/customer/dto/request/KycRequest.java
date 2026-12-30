package com.bankflow.customer.dto.request;

import com.bankflow.customer.enums.IdDocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record KycRequest(
        @NotNull(message = "ID type is required")
        IdDocumentType idType,

        @NotBlank(message = "ID number is required")
        String idNumber,

        LocalDate expiryDate
) {
}
