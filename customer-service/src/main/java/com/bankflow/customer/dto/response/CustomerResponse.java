package com.bankflow.customer.dto.response;

import com.bankflow.customer.enums.CustomerStatus;
import com.bankflow.customer.enums.CustomerType;
import com.bankflow.customer.enums.Gender;
import com.bankflow.customer.enums.KycStatus;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CustomerResponse(
        Long id,
        Long userId,
        String email,
        String phoneNumber,
        CustomerType customerType,
        KycStatus kycStatus,
        CustomerStatus customerStatus,

        // NATURAL customer fields
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String nationality,
        Gender gender,

        // LEGAL customer fields
        String companyName,
        String registrationNumber,
        LocalDate incorporationDate,
        String countryOfIncorporation,
        String taxId,
        String businessType
) {
}
