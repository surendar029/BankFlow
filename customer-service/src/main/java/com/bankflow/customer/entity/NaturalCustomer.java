package com.bankflow.customer.entity;

import com.bankflow.customer.enums.Gender;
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
@Table(name = "natural_customers")
@PrimaryKeyJoinColumn(name = "customer_id")
public class NaturalCustomer extends Customer {

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false, length = 2)
    private String nationality;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Gender gender;
}
