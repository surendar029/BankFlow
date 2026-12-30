package com.bankflow.customer.service;

import com.bankflow.customer.dto.request.LegalCustomerRequest;
import com.bankflow.customer.dto.request.NaturalCustomerRequest;
import com.bankflow.customer.dto.response.CustomerResponse;

public interface CustomerService {

    CustomerResponse createNatural(Long userId, String email, NaturalCustomerRequest request);

    CustomerResponse createLegal(Long userId, String email, LegalCustomerRequest request);

    CustomerResponse updateNatural(Long userId, NaturalCustomerRequest request);

    CustomerResponse updateLegal(Long userId, LegalCustomerRequest request);

    CustomerResponse getMyProfile(Long userId);

    CustomerResponse getCustomerById(Long customerId);
}
