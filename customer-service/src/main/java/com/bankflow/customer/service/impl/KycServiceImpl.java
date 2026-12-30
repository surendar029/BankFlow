package com.bankflow.customer.service.impl;

import com.bankflow.customer.dto.request.KycRequest;
import com.bankflow.customer.dto.response.KycResponse;
import com.bankflow.customer.entity.Customer;
import com.bankflow.customer.entity.KycDetails;
import com.bankflow.customer.enums.KycStatus;
import com.bankflow.customer.exception.BadRequestException;
import com.bankflow.customer.exception.CustomerNotFoundException;
import com.bankflow.customer.exception.DuplicateCustomerException;
import com.bankflow.customer.repository.CustomerRepository;
import com.bankflow.customer.repository.KycRepository;
import com.bankflow.customer.service.KycService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class KycServiceImpl implements KycService {

    private final CustomerRepository customerRepository;
    private final KycRepository kycRepository;

    public KycServiceImpl(CustomerRepository customerRepository, KycRepository kycRepository) {
        this.customerRepository = customerRepository;
        this.kycRepository = kycRepository;
    }

    @Override
    @Transactional
    public KycResponse submitKyc(Long userId, KycRequest request) {
        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer profile not found"));

        if (customer.getKycStatus() == KycStatus.VERIFIED) {
            throw new BadRequestException("KYC is already verified");
        }
        if (request.expiryDate() != null && !request.expiryDate().isAfter(LocalDate.now())) {
            throw new BadRequestException("ID expiry date must be in the future");
        }

        String idNumber = request.idNumber().trim().toUpperCase();
        if (kycRepository.existsByIdTypeAndIdNumberAndCustomerIdNot(request.idType(), idNumber, customer.getId())) {
            throw new DuplicateCustomerException("This ID number is already submitted by another customer");
        }

        KycDetails kyc = kycRepository.findByCustomerId(customer.getId())
                .orElseGet(() -> KycDetails.builder().customer(customer).build());

        kyc.setIdType(request.idType());
        kyc.setIdNumber(idNumber);
        kyc.setExpiryDate(request.expiryDate());
        kyc.setStatus(KycStatus.PENDING);

        customer.setKycStatus(KycStatus.PENDING);
        customerRepository.save(customer);

        return KycResponse.from(kycRepository.save(kyc));
    }

    @Override
    @Transactional(readOnly = true)
    public KycResponse getMyKyc(Long userId) {
        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer profile not found"));
        KycDetails kyc = kycRepository.findByCustomerId(customer.getId())
                .orElseThrow(() -> new CustomerNotFoundException("KYC not submitted yet"));
        return KycResponse.from(kyc);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KycResponse> getPendingKycs() {
        return kycRepository.findByStatus(KycStatus.PENDING).stream()
                .map(KycResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public KycResponse approveKyc(Long kycId, Long adminUserId) {
        return updateStatus(kycId, adminUserId, KycStatus.VERIFIED);
    }

    @Override
    @Transactional
    public KycResponse rejectKyc(Long kycId, Long adminUserId) {
        return updateStatus(kycId, adminUserId, KycStatus.REJECTED);
    }

    private KycResponse updateStatus(Long kycId, Long adminUserId, KycStatus newStatus) {
        KycDetails kyc = kycRepository.findById(kycId)
                .orElseThrow(() -> new CustomerNotFoundException("KYC record not found"));

        if (kyc.getCustomer().getUserId().equals(adminUserId)) {
            throw new BadRequestException("Admin cannot approve or reject their own KYC");
        }
        if (kyc.getStatus() != KycStatus.PENDING) {
            throw new BadRequestException("Only PENDING KYC can be updated (current: " + kyc.getStatus() + ")");
        }

        kyc.setStatus(newStatus);
        Customer customer = kyc.getCustomer();
        customer.setKycStatus(newStatus);
        customerRepository.save(customer);

        return KycResponse.from(kycRepository.save(kyc));
    }
}
