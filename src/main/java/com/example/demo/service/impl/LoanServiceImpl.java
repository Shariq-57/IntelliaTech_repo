package com.example.demo.service.impl;

import com.example.demo.constants.ErrorMessages;
import com.example.demo.constants.PaginationConstants;
import com.example.demo.dto.request.LoanRequest;
import com.example.demo.dto.response.LoanResponse;
import com.example.demo.entity.Customer;
import com.example.demo.entity.Loan;
import com.example.demo.entity.User;
import com.example.demo.enums.LoanStatus;
import com.example.demo.enums.LoanType;
import com.example.demo.exception.AccountNotActiveException;
import com.example.demo.exception.LoanNotApprovableException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.repository.LoanRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.interfaces.LoanService;
import com.example.demo.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public LoanResponse applyLoan(LoanRequest request) {
        log.info("Loan application for customer id: {}", request.customerId());

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.CUSTOMER_NOT_FOUND, "id", request.customerId())));

        BigDecimal monthlyInstallment = calculateEMI(
                request.principalAmount(), request.interestRate(), request.tenureMonths());

        Loan loan = Loan.builder()
                .loanNumber(CodeGenerator.generateLoanNumber())
                .type(request.type())
                .status(LoanStatus.PENDING)
                .principalAmount(request.principalAmount())
                .outstandingBalance(request.principalAmount())
                .interestRate(request.interestRate())
                .tenureMonths(request.tenureMonths())
                .monthlyInstallment(monthlyInstallment)
                .customer(customer)
                .build();

        Loan saved = loanRepository.save(loan);
        log.info("Loan applied with number: {}", saved.getLoanNumber());
        return mapToResponse(saved);
    }

    @Override
    public LoanResponse getLoanById(Long id) {
        log.info("Fetching loan with id: {}", id);
        return loanRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.LOAN_NOT_FOUND, "id", id)));
    }

    @Override
    public Page<LoanResponse> getLoans(int page, int size, String sortBy, String sortDir,
                                       LoanStatus status, LoanType type) {

        log.info("Fetching loans — page: {}, size: {}, status: {}, type: {}", page, size, status, type);

        Sort sort = sortDir.equalsIgnoreCase(PaginationConstants.DEFAULT_SORT_DIR)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        // No filters
        if (status == null && type == null) {
            return loanRepository.findAll(pageable).map(this::mapToResponse);
        }

        // Both filters
        if (status != null && type != null) {
            return loanRepository.findByStatusAndType(status, type, pageable)
                    .map(this::mapToResponse);
        }

        // Only status
        if (status != null) {
            return loanRepository.findByStatus(status, pageable)
                    .map(this::mapToResponse);
        }

        // Only type
        return loanRepository.findByType(type, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public LoanResponse getLoanByNumber(String loanNumber) {
        log.info("Fetching loan with number: {}", loanNumber);
        return loanRepository.findByLoanNumber(loanNumber)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.LOAN_NOT_FOUND, "number", loanNumber)));
    }

    @Override
    public List<LoanResponse> getLoansByCustomerId(Long customerId) {
        log.info("Fetching loans for customer id: {}", customerId);
        return loanRepository.findByCustomerId(customerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public LoanResponse approveLoan(Long id, String approvedByEmail) {
        log.info("Approving loan id: {} by: {}", id, approvedByEmail);

        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.LOAN_NOT_FOUND, "id", id)));

        // Only PENDING loans can be approved
        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new LoanNotApprovableException(
                    String.format(ErrorMessages.LOAN_NOT_APPROVABLE, loan.getLoanNumber()));
        }

        User approver = userRepository.findByEmail(approvedByEmail)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.USER_NOT_FOUND, "email", approvedByEmail)));

        if (!approver.isActive()) {
            throw new AccountNotActiveException(String.format("Inactive user cannot be approve the loan", "id", approver.isActive()));
        }

        loan.setStatus(LoanStatus.APPROVED);
        loan.setApprovedBy(approver);
        loan.setStartDate(LocalDate.now());
        loan.setEndDate(LocalDate.now().plusMonths(loan.getTenureMonths()));

        Loan updated = loanRepository.save(loan);
        log.info("Loan approved: {}", updated.getLoanNumber());
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public LoanResponse rejectLoan(Long id) {
        log.info("Rejecting loan id: {}", id);

        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.LOAN_NOT_FOUND, "id", id)));

        // Only PENDING loans can be reject
        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new LoanNotApprovableException(
                    String.format(ErrorMessages.LOAN_NOT_APPROVABLE, loan.getLoanNumber()));
        }

        loan.setStatus(LoanStatus.REJECTED);
        Loan updated = loanRepository.save(loan);
        log.info("Loan rejected: {}", updated.getLoanNumber());
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void closeLoan(Long id) {
        log.info("Closing loan id: {}", id);

        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.LOAN_NOT_FOUND, "id", id)));

        // Only APPROVED loans can be close
        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new LoanNotApprovableException(
                    String.format(ErrorMessages.LOAN_NOT_APPROVABLE, loan.getLoanNumber()));
        }

        loan.setStatus(LoanStatus.CLOSED);
        loanRepository.save(loan);
        log.info("Loan closed: {}", loan.getLoanNumber());
    }

    // EMI Formula: P * R * (1+R)^N / ((1+R)^N - 1)
    private BigDecimal calculateEMI(BigDecimal principal, Double annualRate, Integer months) {
        double monthlyRate = annualRate / 12 / 100;
        double emi = (principal.doubleValue() * monthlyRate *
                Math.pow(1 + monthlyRate, months)) /
                (Math.pow(1 + monthlyRate, months) - 1);
        return BigDecimal.valueOf(emi).setScale(2, RoundingMode.HALF_UP);
    }

    private LoanResponse mapToResponse(Loan loan) {
        String approvedBy = loan.getApprovedBy() != null
                ? loan.getApprovedBy().getFirstName() + " " + loan.getApprovedBy().getLastName()
                : null;

        return new LoanResponse(
                loan.getId(),
                loan.getLoanNumber(),
                loan.getType(),
                loan.getStatus(),
                loan.getPrincipalAmount(),
                loan.getOutstandingBalance(),
                loan.getInterestRate(),
                loan.getTenureMonths(),
                loan.getMonthlyInstallment(),
                loan.getStartDate(),
                loan.getEndDate(),
                loan.getCustomer().getFirstName() + " " + loan.getCustomer().getLastName(),
                approvedBy,
                loan.getCreatedAt()
        );
    }
}