package com.example.demo.service.interfaces;

import com.example.demo.dto.request.CustomerRequest;
import com.example.demo.dto.response.CustomerResponse;
import com.example.demo.enums.CustomerStatus;
import org.springframework.data.domain.Page;

public interface CustomerService {

    CustomerResponse createCustomer(CustomerRequest request);

    CustomerResponse getCustomerById(Long id);

    CustomerResponse getCustomerByCode(String customerCode);

    Page<CustomerResponse> getCustomers(int page, int size, String sortBy, String sortDir,
                                        CustomerStatus status, String firstName);

    void restoreCustomer(Long id);

    Page<CustomerResponse> getDeletedCustomers(int page, int size);

    CustomerResponse updateCustomer(Long id, CustomerRequest request);

    void deleteCustomer(Long id);

    void updateCustomerStatus(Long id, CustomerStatus status);
}
