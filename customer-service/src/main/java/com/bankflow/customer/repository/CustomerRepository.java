package com.bankflow.customer.repository;

import com.bankflow.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);

    @Query("SELECT COUNT(l) > 0 FROM LegalCustomer l WHERE l.registrationNumber = :regNo")
    boolean existsByRegistrationNumber(@Param("regNo") String registrationNumber);
}
