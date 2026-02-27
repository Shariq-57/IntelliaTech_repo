package com.example.demo.controller;

import com.example.demo.constants.ApiRoutes;
import com.example.demo.constants.PaginationConstants;
import com.example.demo.constants.SuccessMessages;
import com.example.demo.dto.request.LoanRequest;
import com.example.demo.dto.response.ApiResponse;
import com.example.demo.dto.response.LoanResponse;
import com.example.demo.enums.LoanStatus;
import com.example.demo.enums.LoanType;
import com.example.demo.service.interfaces.LoanService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiRoutes.LOANS)
@RequiredArgsConstructor
@SecurityRequirement(name = "basicAuth")
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    public ResponseEntity<ApiResponse<LoanResponse>> applyLoan(
            @Valid @RequestBody LoanRequest request) {
        LoanResponse response = loanService.applyLoan(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, SuccessMessages.LOAN_APPLIED, HttpStatus.CREATED));
    }

    @GetMapping(ApiRoutes.LOAN_BY_ID)
    public ResponseEntity<ApiResponse<LoanResponse>> getLoanById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                loanService.getLoanById(id), SuccessMessages.LOAN_FETCHED));
    }

    @GetMapping(ApiRoutes.LOAN_BY_NUMBER)
    public ResponseEntity<ApiResponse<LoanResponse>> getLoanByNumber(
            @PathVariable String loanNumber) {
        return ResponseEntity.ok(ApiResponse.success(
                loanService.getLoanByNumber(loanNumber), SuccessMessages.LOAN_FETCHED));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<LoanResponse>>> getLoans(
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_PAGE_NUMBER + "") int page,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE + "") int size,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_SORT_DIR) String sortDir,
            @RequestParam(required = false) LoanStatus status,
            @RequestParam(required = false) LoanType type
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                loanService.getLoans(page, size, sortBy, sortDir, status, type),
                SuccessMessages.LOAN_FETCHED));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getLoansByCustomerId(
            @PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.success(
                loanService.getLoansByCustomerId(customerId),
                SuccessMessages.LOAN_FETCHED));
    }

    @PatchMapping(ApiRoutes.LOAN_APPROVE)
    public ResponseEntity<ApiResponse<LoanResponse>> approveLoan(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(
                loanService.approveLoan(id, userDetails.getUsername()),
                SuccessMessages.LOAN_APPROVED));
    }

    @PatchMapping(ApiRoutes.LOAN_REJECT)
    public ResponseEntity<ApiResponse<LoanResponse>> rejectLoan(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                loanService.rejectLoan(id), SuccessMessages.LOAN_REJECTED));
    }

    @PatchMapping(ApiRoutes.LOAN_CLOSE)
    public ResponseEntity<ApiResponse<Void>> closeLoan(@PathVariable Long id) {
        loanService.closeLoan(id);
        return ResponseEntity.ok(ApiResponse.success(SuccessMessages.LOAN_CLOSED));
    }
}