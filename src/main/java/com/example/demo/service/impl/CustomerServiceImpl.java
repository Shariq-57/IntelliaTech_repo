package com.example.demo.service.impl;

import com.example.demo.constants.ErrorMessages;
import com.example.demo.constants.PaginationConstants;
import com.example.demo.dto.request.CustomerRequest;
import com.example.demo.dto.response.CustomerResponse;
import com.example.demo.entity.Customer;
import com.example.demo.entity.User;
import com.example.demo.enums.CustomerStatus;
import com.example.demo.enums.Role;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.interfaces.CustomerService;
import com.example.demo.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        log.info("Creating customer with email: {}", request.email());

        // Duplicate checks
        if (customerRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException(
                    String.format(ErrorMessages.CUSTOMER_EMAIL_EXISTS, request.email()));
        }
        if (customerRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new DuplicateResourceException(
                    String.format(ErrorMessages.CUSTOMER_PHONE_EXISTS, request.phoneNumber()));
        }
        if (customerRepository.existsByNationalId(request.nationalId())) {
            throw new DuplicateResourceException(
                    String.format(ErrorMessages.CUSTOMER_NID_EXISTS, request.nationalId()));
        }

        // Firstly we make user for login
        User customerUser = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .phoneNumber(request.phoneNumber())
                .role(Role.CUSTOMER)
                .isActive(true)
                .build();

        userRepository.save(customerUser);
        log.info("User account created for customer: {}", request.email());

        // Then we will make customer for personal info
        Customer customer = Customer.builder()
                .customerCode(CodeGenerator.generateCustomerCode())
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .nationalId(request.nationalId())
                .dateOfBirth(request.dateOfBirth())
                .gender(request.gender())
                .status(CustomerStatus.ACTIVE)
                .address(request.address())
                .build();

        Customer saved = customerRepository.save(customer);
        log.info("Customer created with code: {}", saved.getCustomerCode());
        return mapToResponse(saved);
    }

    @Override
    public CustomerResponse getCustomerById(Long id) {
        log.info("Fetching customer with id: {}", id);
        return customerRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.CUSTOMER_NOT_FOUND, "id", id)));
    }

    @Override
    public CustomerResponse getCustomerByCode(String customerCode) {
        log.info("Fetching customer with code: {}", customerCode);
        return customerRepository.findByCustomerCode(customerCode)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.CUSTOMER_NOT_FOUND, "code", customerCode)));
    }

    @Override
    public Page<CustomerResponse> getCustomers(int page, int size, String sortBy, String sortDir,
                                               CustomerStatus status, String name) {

        log.info("Fetching customers — page: {}, size: {}, status: {}, name: {}", page, size, status, name);

        Sort sort = sortDir.equalsIgnoreCase(PaginationConstants.DEFAULT_SORT_DIR)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        // No filters
        if (status == null && (name == null || name.isBlank())) {
            return customerRepository.findAll(pageable).map(this::mapToResponse);
        }

        // Both filters
        if (status != null && name != null && !name.isBlank()) {
            return customerRepository.findByStatusAndFirstNameContainingIgnoreCase(status, name, pageable)
                    .map(this::mapToResponse);
        }

        // Only status
        if (status != null) {
            return customerRepository.findByStatus(status, pageable)
                    .map(this::mapToResponse);
        }

        // Only name
        return customerRepository.findByFirstNameContainingIgnoreCase(name, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<CustomerResponse> getDeletedCustomers(int page, int size) {
        log.info("Fetching deleted customers — page: {}, size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        return customerRepository.findAllDeleted(pageable).map(this::mapToResponse);
    }

    @Override
    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        log.info("Updating customer with id: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.CUSTOMER_NOT_FOUND, "id", id)));

        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setPhoneNumber(request.phoneNumber());
        customer.setDateOfBirth(request.dateOfBirth());
        customer.setGender(request.gender());
        customer.setAddress(request.address());

        Customer updated = customerRepository.save(customer);
        log.info("Customer updated successfully with id: {}", updated.getId());
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteCustomer(Long id) {
        log.info("Soft deleting customer with id: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.CUSTOMER_NOT_FOUND, "id", id)));

        // ✅ Hard delete nahi — sirf flag set karo
        customer.setDeleted(true);
        customer.setDeletedAt(LocalDateTime.now());
        customer.setStatus(CustomerStatus.INACTIVE);

        customerRepository.save(customer);
        log.info("Customer soft deleted with id: {}", id);
    }

    @Override
    @Transactional
    public void restoreCustomer(Long id) {
        log.info("Restoring customer with id: {}", id);

        // ⚠️ @SQLRestriction bypass karna padega — deleted record dhundne ke liye
        Customer customer = customerRepository.findByIdIncludingDeleted(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.CUSTOMER_NOT_FOUND, "id", id)));

        customer.setDeleted(false);
        customer.setDeletedAt(null);
        customer.setStatus(CustomerStatus.ACTIVE);

        customerRepository.save(customer);
        log.info("Customer restored with id: {}", id);
    }

    @Override
    @Transactional
    public void updateCustomerStatus(Long id, CustomerStatus status) {
        log.info("Updating customer status to: {} for id: {}", status, id);
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.CUSTOMER_NOT_FOUND, "id", id)));
        customer.setStatus(status);
        customerRepository.save(customer);
        log.info("Customer status updated successfully");
    }

    private CustomerResponse mapToResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getCustomerCode(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getNationalId(),
                customer.getDateOfBirth(),
                customer.getGender(),
                customer.getStatus(),
                customer.getAddress(),
                customer.getCreatedAt()
        );
    }
}