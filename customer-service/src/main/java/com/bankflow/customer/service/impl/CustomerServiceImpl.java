package com.bankflow.customer.service.impl;

import com.bankflow.customer.dto.request.LegalCustomerRequest;
import com.bankflow.customer.dto.request.NaturalCustomerRequest;
import com.bankflow.customer.dto.response.CustomerResponse;
import com.bankflow.customer.entity.Customer;
import com.bankflow.customer.entity.LegalCustomer;
import com.bankflow.customer.entity.NaturalCustomer;
import com.bankflow.customer.enums.CustomerStatus;
import com.bankflow.customer.enums.CustomerType;
import com.bankflow.customer.enums.KycStatus;
import com.bankflow.customer.exception.BadRequestException;
import com.bankflow.customer.exception.CustomerNotFoundException;
import com.bankflow.customer.exception.DuplicateCustomerException;
import com.bankflow.customer.mapper.CustomerMapper;
import com.bankflow.customer.repository.CustomerRepository;
import com.bankflow.customer.service.CustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerServiceImpl(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    @Override
    @Transactional
    public CustomerResponse createNatural(Long userId, String email, NaturalCustomerRequest request) {
        ensureNewCustomer(userId, request.phoneNumber());
        validateAdult(request.dateOfBirth());

        NaturalCustomer customer = NaturalCustomer.builder()
                .userId(userId)
                .email(email.trim().toLowerCase())
                .phoneNumber(request.phoneNumber().trim())
                .customerType(CustomerType.NATURAL)
                .kycStatus(KycStatus.NOT_STARTED)
                .customerStatus(CustomerStatus.ACTIVE)
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .dateOfBirth(request.dateOfBirth())
                .nationality(request.nationality().trim().toUpperCase())
                .gender(request.gender())
                .build();

        return customerMapper.toResponse(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public CustomerResponse createLegal(Long userId, String email, LegalCustomerRequest request) {
        ensureNewCustomer(userId, request.phoneNumber());
        String regNo = request.registrationNumber().trim();
        if (customerRepository.existsByRegistrationNumber(regNo)) {
            throw new DuplicateCustomerException("Registration number is already registered");
        }

        LegalCustomer customer = LegalCustomer.builder()
                .userId(userId)
                .email(email.trim().toLowerCase())
                .phoneNumber(request.phoneNumber().trim())
                .customerType(CustomerType.LEGAL)
                .kycStatus(KycStatus.NOT_STARTED)
                .customerStatus(CustomerStatus.ACTIVE)
                .companyName(request.companyName().trim())
                .registrationNumber(regNo)
                .incorporationDate(request.incorporationDate())
                .countryOfIncorporation(request.countryOfIncorporation().trim().toUpperCase())
                .taxId(request.taxId() != null ? request.taxId().trim() : null)
                .businessType(request.businessType() != null ? request.businessType().trim() : null)
                .build();

        return customerMapper.toResponse(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public CustomerResponse updateNatural(Long userId, NaturalCustomerRequest request) {
        Customer existing = findByUserIdOrThrow(userId);
        if (!(existing instanceof NaturalCustomer natural)) {
            throw new BadRequestException("This profile is not a NATURAL customer");
        }
        ensurePhoneAvailable(request.phoneNumber(), natural.getId());
        validateAdult(request.dateOfBirth());

        natural.setPhoneNumber(request.phoneNumber().trim());
        natural.setFirstName(request.firstName().trim());
        natural.setLastName(request.lastName().trim());
        natural.setDateOfBirth(request.dateOfBirth());
        natural.setNationality(request.nationality().trim().toUpperCase());
        natural.setGender(request.gender());

        return customerMapper.toResponse(customerRepository.save(natural));
    }

    @Override
    @Transactional
    public CustomerResponse updateLegal(Long userId, LegalCustomerRequest request) {
        Customer existing = findByUserIdOrThrow(userId);
        if (!(existing instanceof LegalCustomer legal)) {
            throw new BadRequestException("This profile is not a LEGAL customer");
        }
        ensurePhoneAvailable(request.phoneNumber(), legal.getId());

        String regNo = request.registrationNumber().trim();
        if (!legal.getRegistrationNumber().equals(regNo)) {
            throw new BadRequestException("Registration number cannot be changed");
        }

        legal.setPhoneNumber(request.phoneNumber().trim());
        legal.setCompanyName(request.companyName().trim());
        legal.setIncorporationDate(request.incorporationDate());
        legal.setCountryOfIncorporation(request.countryOfIncorporation().trim().toUpperCase());
        legal.setTaxId(request.taxId() != null ? request.taxId().trim() : null);
        legal.setBusinessType(request.businessType() != null ? request.businessType().trim() : null);

        return customerMapper.toResponse(customerRepository.save(legal));
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getMyProfile(Long userId) {
        return customerMapper.toResponse(findByUserIdOrThrow(userId));
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));
        return customerMapper.toResponse(customer);
    }

    private void ensureNewCustomer(Long userId, String phoneNumber) {
        if (customerRepository.existsByUserId(userId)) {
            throw new DuplicateCustomerException("Customer profile already exists for this user");
        }
        if (customerRepository.existsByPhoneNumber(phoneNumber.trim())) {
            throw new DuplicateCustomerException("Phone number is already registered");
        }
    }

    private void ensurePhoneAvailable(String phoneNumber, Long currentCustomerId) {
        if (customerRepository.existsByPhoneNumberAndIdNot(phoneNumber.trim(), currentCustomerId)) {
            throw new DuplicateCustomerException("Phone number is already registered");
        }
    }

    private Customer findByUserIdOrThrow(Long userId) {
        return customerRepository.findByUserId(userId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer profile not found"));
    }

    private void validateAdult(LocalDate dateOfBirth) {
        if (Period.between(dateOfBirth, LocalDate.now()).getYears() < 18) {
            throw new BadRequestException("Customer must be at least 18 years old");
        }
    }
}
