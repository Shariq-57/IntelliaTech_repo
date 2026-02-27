package com.example.demo.controller;

import com.example.demo.constants.ApiRoutes;
import com.example.demo.constants.PaginationConstants;
import com.example.demo.constants.SuccessMessages;
import com.example.demo.dto.request.TransactionRequest;
import com.example.demo.dto.response.ApiResponse;
import com.example.demo.dto.response.TransactionResponse;
import com.example.demo.enums.TransactionStatus;
import com.example.demo.enums.TransactionType;
import com.example.demo.service.interfaces.TransactionService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiRoutes.TRANSACTIONS)
@RequiredArgsConstructor
@SecurityRequirement(name = "basicAuth")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping(ApiRoutes.TRANSACTION_DEPOSIT)
    public ResponseEntity<ApiResponse<TransactionResponse>> deposit(
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        TransactionResponse response = transactionService.deposit(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, SuccessMessages.DEPOSIT_SUCCESS, HttpStatus.CREATED));
    }

    @PostMapping(ApiRoutes.TRANSACTION_WITHDRAW)
    public ResponseEntity<ApiResponse<TransactionResponse>> withdraw(
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        TransactionResponse response = transactionService.withdraw(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, SuccessMessages.WITHDRAW_SUCCESS, HttpStatus.CREATED));
    }

    @PostMapping(ApiRoutes.TRANSACTION_TRANSFER)
    public ResponseEntity<ApiResponse<TransactionResponse>> transfer(
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        TransactionResponse response = transactionService.transfer(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, SuccessMessages.TRANSFER_SUCCESS, HttpStatus.CREATED));
    }

    @GetMapping(ApiRoutes.TRANSACTION_BY_ID)
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                transactionService.getTransactionById(id), SuccessMessages.TRANSFER_FETCHED));
    }

    @GetMapping(ApiRoutes.TRANSACTION_BY_REF)
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionByRef(
            @PathVariable String ref) {
        return ResponseEntity.ok(ApiResponse.success(
                transactionService.getTransactionByRef(ref), SuccessMessages.TRANSFER_FETCHED));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getTransactions(
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_PAGE_NUMBER + "") int page,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE + "") int size,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_SORT_DIR) String sortDir,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) TransactionStatus status,
            @RequestParam(required = false) Long accountId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                transactionService.getTransactions(page, size, sortBy, sortDir, type, status, accountId),
                SuccessMessages.TRANSFER_FETCHED));
    }
}