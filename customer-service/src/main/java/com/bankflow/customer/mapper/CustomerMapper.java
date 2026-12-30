package com.bankflow.customer.mapper;

import com.bankflow.customer.dto.response.CustomerResponse;
import com.bankflow.customer.entity.Customer;
import com.bankflow.customer.entity.LegalCustomer;
import com.bankflow.customer.entity.NaturalCustomer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerResponse toResponse(Customer customer) {
        if (customer instanceof NaturalCustomer n) {
            return new CustomerResponse(
                    n.getId(), n.getUserId(), n.getEmail(), n.getPhoneNumber(),
                    n.getCustomerType(), n.getKycStatus(), n.getCustomerStatus(),
                    n.getFirstName(), n.getLastName(), n.getDateOfBirth(), n.getNationality(), n.getGender(),
                    null, null, null, null, null, null
            );
        }

        if (customer instanceof LegalCustomer l) {
            return new CustomerResponse(
                    l.getId(), l.getUserId(), l.getEmail(), l.getPhoneNumber(),
                    l.getCustomerType(), l.getKycStatus(), l.getCustomerStatus(),
                    null, null, null, null, null,
                    l.getCompanyName(), l.getRegistrationNumber(), l.getIncorporationDate(),
                    l.getCountryOfIncorporation(), l.getTaxId(), l.getBusinessType()
            );
        }

        return new CustomerResponse(
                customer.getId(), customer.getUserId(), customer.getEmail(), customer.getPhoneNumber(),
                customer.getCustomerType(), customer.getKycStatus(), customer.getCustomerStatus(),
                null, null, null, null, null,
                null, null, null, null, null, null
        );
    }
}
