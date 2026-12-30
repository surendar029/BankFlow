package com.bankflow.customer.repository;

import com.bankflow.customer.entity.KycDetails;
import com.bankflow.customer.enums.IdDocumentType;
import com.bankflow.customer.enums.KycStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KycRepository extends JpaRepository<KycDetails, Long> {

    Optional<KycDetails> findByCustomerId(Long customerId);

    List<KycDetails> findByStatus(KycStatus status);

    boolean existsByIdTypeAndIdNumberAndCustomerIdNot(IdDocumentType idType, String idNumber, Long customerId);
}
