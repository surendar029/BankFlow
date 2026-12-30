package com.bankflow.customer.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record LegalCustomerRequest(
        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^\\+[1-9]\\d{7,14}$", message = "Phone number must be in E.164 format")
        String phoneNumber,

        @NotBlank(message = "Company name is required")
        String companyName,

        @NotBlank(message = "Registration number is required")
        String registrationNumber,

        @NotNull(message = "Incorporation date is required")
        @PastOrPresent(message = "Incorporation date cannot be in the future")
        LocalDate incorporationDate,

        @NotBlank(message = "Country of incorporation is required")
        @Pattern(regexp = "^[A-Za-z]{2}$", message = "Country must be a 2-letter ISO code")
        String countryOfIncorporation,

        String taxId,

        String businessType
) {
}
