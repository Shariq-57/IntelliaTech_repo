package com.example.demo.service.interfaces;

import com.example.demo.dto.request.LoanRequest;
import com.example.demo.dto.response.LoanResponse;
import com.example.demo.enums.LoanStatus;
import com.example.demo.enums.LoanType;
import org.springframework.data.domain.Page;

import java.util.List;

public interface LoanService {

    LoanResponse applyLoan(LoanRequest request);

    LoanResponse getLoanById(Long id);

    LoanResponse getLoanByNumber(String loanNumber);

    Page<LoanResponse> getLoans(int page, int size, String sortBy, String sortDir,
                                LoanStatus status, LoanType type);

    List<LoanResponse> getLoansByCustomerId(Long customerId);

    LoanResponse approveLoan(Long id, String approvedByEmail);

    LoanResponse rejectLoan(Long id);

    void closeLoan(Long id);
}