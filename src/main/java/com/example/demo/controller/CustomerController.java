package com.example.demo.controller;

import com.example.demo.constants.ApiRoutes;
import com.example.demo.constants.PaginationConstants;
import com.example.demo.constants.SuccessMessages;
import com.example.demo.dto.request.CustomerRequest;
import com.example.demo.dto.response.ApiResponse;
import com.example.demo.dto.response.CustomerResponse;
import com.example.demo.enums.CustomerStatus;
import com.example.demo.service.interfaces.CustomerService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiRoutes.CUSTOMERS)
@RequiredArgsConstructor
@SecurityRequirement(name = "basicAuth")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(
            @Valid @RequestBody CustomerRequest request) {
        CustomerResponse response = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, SuccessMessages.CUSTOMER_CREATED, HttpStatus.CREATED));
    }

    @GetMapping(ApiRoutes.CUSTOMER_BY_ID)
    public ResponseEntity<ApiResponse<CustomerResponse>> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                customerService.getCustomerById(id), SuccessMessages.CUSTOMER_FETCHED));
    }

    @GetMapping(ApiRoutes.CUSTOMER_BY_CODE)
    public ResponseEntity<ApiResponse<CustomerResponse>> getCustomerByCode(
            @PathVariable String customerCode) {
        return ResponseEntity.ok(ApiResponse.success(
                customerService.getCustomerByCode(customerCode), SuccessMessages.CUSTOMER_FETCHED));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<CustomerResponse>>> getCustomers(
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_PAGE_NUMBER + "") int page,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE + "") int size,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_SORT_DIR) String sortDir,
            @RequestParam(required = false) CustomerStatus status,
            @RequestParam(required = false) String name
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                customerService.getCustomers(page, size, sortBy, sortDir, status, name),
                SuccessMessages.CUSTOMER_FETCHED));
    }

    @GetMapping(ApiRoutes.GET_DELETED_CUSTOMER_)
    public ResponseEntity<ApiResponse<Page<CustomerResponse>>> getDeletedCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                customerService.getDeletedCustomers(page, size),
                "Deleted customers fetched"));
    }

    @PutMapping(ApiRoutes.CUSTOMER_BY_ID)
    public ResponseEntity<ApiResponse<CustomerResponse>> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                customerService.updateCustomer(id, request), SuccessMessages.CUSTOMER_UPDATED));
    }

    @PatchMapping(ApiRoutes.CUSTOMER_STATUS_UPDATE)
    public ResponseEntity<ApiResponse<Void>> updateCustomerStatus(
            @PathVariable Long id,
            @RequestParam CustomerStatus status) {
        customerService.updateCustomerStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Customer status updated successfully"));
    }

    @DeleteMapping(ApiRoutes.CUSTOMER_BY_ID)
    public ResponseEntity<ApiResponse<Void>> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.ok(ApiResponse.success(SuccessMessages.CUSTOMER_DELETED));
    }

    @PatchMapping("/{id}/restore")
    public ResponseEntity<ApiResponse<Void>> restoreCustomer(@PathVariable Long id) {
        customerService.restoreCustomer(id);
        return ResponseEntity.ok(ApiResponse.success("Customer restored successfully"));
    }
}