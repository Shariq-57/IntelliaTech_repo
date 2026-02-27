package com.example.demo.controller;

import com.example.demo.constants.PaginationConstants;
import com.example.demo.constants.SuccessMessages;
import com.example.demo.dto.request.AccountRequest;
import com.example.demo.dto.response.AccountResponse;
import com.example.demo.dto.response.ApiResponse;
import com.example.demo.enums.AccountStatus;
import com.example.demo.enums.AccountType;
import com.example.demo.service.interfaces.AccountService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@SecurityRequirement(name = "basicAuth")
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<ApiResponse<AccountResponse>> createAccount(
            @Valid @RequestBody AccountRequest request) {
        AccountResponse response = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, SuccessMessages.ACCOUNT_CREATED, HttpStatus.CREATED));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccountById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                accountService.getAccountById(id), SuccessMessages.ACCOUNT_FETCHED));
    }

    @GetMapping("/number/{accountNumber}")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccountByNumber(
            @PathVariable String accountNumber) {
        return ResponseEntity.ok(ApiResponse.success(
                accountService.getAccountByNumber(accountNumber), SuccessMessages.ACCOUNT_FETCHED));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<AccountResponse>>> getAccounts(
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_PAGE_NUMBER + "") int page,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE + "") int size,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_SORT_DIR) String sortDir,
            @RequestParam(required = false) AccountStatus status,
            @RequestParam(required = false) AccountType type
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                accountService.getAccounts(page, size, sortBy, sortDir, status, type),
                SuccessMessages.ACCOUNT_FETCHED));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> getAccountsByCustomerId(
            @PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.success(
                accountService.getAccountsByCustomerId(customerId),
                SuccessMessages.ACCOUNT_FETCHED));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountResponse>> updateAccount(
            @PathVariable Long id,
            @Valid @RequestBody AccountRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                accountService.updateAccount(id, request), SuccessMessages.ACCOUNT_UPDATED));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Void>> updateAccountStatus(
            @PathVariable Long id,
            @RequestParam AccountStatus status) {
        accountService.updateAccountStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Account status updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.ok(ApiResponse.success(SuccessMessages.ACCOUNT_DELETED));
    }
}