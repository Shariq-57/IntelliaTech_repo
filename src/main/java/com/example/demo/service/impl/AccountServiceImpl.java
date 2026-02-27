package com.example.demo.service.impl;

import com.example.demo.constants.AppConstants;
import com.example.demo.constants.ErrorMessages;
import com.example.demo.constants.PaginationConstants;
import com.example.demo.dto.request.AccountRequest;
import com.example.demo.dto.response.AccountResponse;
import com.example.demo.entity.Account;
import com.example.demo.entity.Branch;
import com.example.demo.entity.Customer;
import com.example.demo.enums.AccountStatus;
import com.example.demo.enums.AccountType;
import com.example.demo.enums.BranchStatus;
import com.example.demo.exception.InsufficientBalanceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.AccountRepository;
import com.example.demo.repository.BranchRepository;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.service.interfaces.AccountService;
import com.example.demo.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final BranchRepository branchRepository;

    @Override
    @Transactional
    public AccountResponse createAccount(AccountRequest request) {
        log.info("Creating account for customer id: {}", request.customerId());

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.CUSTOMER_NOT_FOUND, "id", request.customerId())));

        Branch branch = branchRepository.findById(request.branchId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.BRANCH_NOT_FOUND, "id", request.branchId())));

        if (branch.getStatus() == BranchStatus.INACTIVE || branch.getStatus() == BranchStatus.UNDER_MAINTENANCE) {
            throw new ResourceNotFoundException(
                    String.format(ErrorMessages.BRANCH_STATUS, "id", branch.getStatus()));
        }


        BigDecimal minimumBalance = switch (request.type()) {
            case SAVING        -> AppConstants.MIN_BALANCE;  // 500
            case CURRENT       -> AppConstants.MIN_BALANCE_CURRENT;  // 2000
            case FIXED_DEPOSIT -> AppConstants.MIN_BALANCE_FIXED;    // 1000
        };

        if (request.initialDeposit().compareTo(minimumBalance) < 0) {
            throw new InsufficientBalanceException(
                    String.format(ErrorMessages.INITIAL_DEPOSIT_TOO_LOW,
                            minimumBalance, request.type()));
        }


        Account account = Account.builder()
                .accountNumber(CodeGenerator.generateAccountNumber())
                .type(request.type())
                .status(AccountStatus.ACTIVE)
                .balance(request.initialDeposit())
                .minimumBalance(minimumBalance)
                .currency(request.currency())
                .customer(customer)
                .branch(branch)
                .build();

        Account saved = accountRepository.save(account);
        log.info("Account created with number: {}", saved.getAccountNumber());
        return mapToResponse(saved);
    }

    @Override
    public AccountResponse getAccountById(Long id) {
        log.info("Fetching account with id: {}", id);
        return accountRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.ACCOUNT_NOT_FOUND, "id", id)));
    }

    @Override
    public AccountResponse getAccountByNumber(String accountNumber) {
        log.info("Fetching account with number: {}", accountNumber);
        return accountRepository.findByAccountNumber(accountNumber)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.ACCOUNT_NOT_FOUND, "number", accountNumber)));
    }

    @Override
    public Page<AccountResponse> getAccounts(int page, int size, String sortBy, String sortDir,
                                             AccountStatus status, AccountType type) {

        log.info("Fetching accounts — page: {}, size: {}, status: {}, type: {}", page, size, status, type);

        Sort sort = sortDir.equalsIgnoreCase(PaginationConstants.DEFAULT_SORT_DIR)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        // No filters return all
        if (status == null && type == null) {
            return accountRepository.findAll(pageable).map(this::mapToResponse);
        }

        // Both filters
        if (status != null && type != null) {
            return accountRepository.findByStatusAndType(status, type, pageable)
                    .map(this::mapToResponse);
        }

        // Only status
        if (status != null) {
            return accountRepository.findByStatus(status, pageable)
                    .map(this::mapToResponse);
        }

        // Only type
        return accountRepository.findByType(type, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public List<AccountResponse> getAccountsByCustomerId(Long customerId) {
        log.info("Fetching accounts for customer id: {}", customerId);
        return accountRepository.findByCustomerId(customerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public AccountResponse updateAccount(Long id, AccountRequest request) {
        log.info("Updating account with id: {}", id);

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.ACCOUNT_NOT_FOUND, "id", id)));

        account.setType(request.type());
        account.setCurrency(request.currency());

        if (account.getType().equals(AccountType.CURRENT)) {
            if (account.getBalance().compareTo(AppConstants.MIN_BALANCE_CURRENT) < 2000) {
                throw new ResourceNotFoundException("Current account must maintain minimum 2000 rupees");
            }
        }

        // Update branch if provided
        if (request.branchId() != null) {
            Branch branch = branchRepository.findById(request.branchId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            String.format(ErrorMessages.BRANCH_NOT_FOUND, "id", request.branchId())
                    ));
            account.setBranch(branch);
        }

        Account updated = accountRepository.save(account);
        log.info("Account updated successfully with id: {}", updated.getId());
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void updateAccountStatus(Long id, AccountStatus status) {
        log.info("Updating account status to: {} for id: {}", status, id);

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.ACCOUNT_NOT_FOUND, "id", id)));

        account.setStatus(status);
        accountRepository.save(account);
        log.info("Account status updated successfully");
    }

//    @Override
//    @Transactional
//    public void deleteAccount(Long id) {
//        log.info("Deleting account with id: {}", id);
//
//        Account account = accountRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException(
//                        String.format(ErrorMessages.ACCOUNT_NOT_FOUND, "id", id)));
//
//        accountRepository.delete(account);
//        log.info("Account deleted with id: {}", id);
//    }

    // ✅ AccountServiceImpl.java
    @Override
    @Transactional
    public void deleteAccount(Long id) {
        log.info("Soft deleting account with id: {}", id);

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.ACCOUNT_NOT_FOUND, "id", id)));

        account.setDeleted(true);
        account.setDeletedAt(LocalDateTime.now());
        account.setStatus(AccountStatus.CLOSED);

        accountRepository.save(account);
        log.info("Account soft deleted with id: {}", id);
    }

    private AccountResponse mapToResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getType(),
                account.getStatus(),
                account.getBalance(),
                account.getMinimumBalance(),
                account.getCurrency(),
                account.getCustomer().getFirstName() + " " + account.getCustomer().getLastName(),
                account.getBranch().getBranchName(),
                account.getOpenedAt()
        );
    }
}