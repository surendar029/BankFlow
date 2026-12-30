package com.bankflow.customer.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "legal_customers")
@PrimaryKeyJoinColumn(name = "customer_id")
public class LegalCustomer extends Customer {

    @Column(name = "company_name", nullable = false, length = 200)
    private String companyName;

    @Column(name = "registration_number", nullable = false, unique = true, length = 100)
    private String registrationNumber;

    @Column(name = "incorporation_date", nullable = false)
    private LocalDate incorporationDate;

    @Column(name = "country_of_incorporation", nullable = false, length = 2)
    private String countryOfIncorporation;

    @Column(name = "tax_id", length = 100)
    private String taxId;

    @Column(name = "business_type", length = 100)
    private String businessType;
}
