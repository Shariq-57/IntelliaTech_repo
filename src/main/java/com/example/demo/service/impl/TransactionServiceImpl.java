package com.example.demo.service.impl;

import com.example.demo.constants.AppConstants;
import com.example.demo.constants.ErrorMessages;
import com.example.demo.constants.PaginationConstants;
import com.example.demo.dto.request.TransactionRequest;
import com.example.demo.dto.response.TransactionResponse;
import com.example.demo.entity.Account;
import com.example.demo.entity.Transaction;
import com.example.demo.entity.User;
import com.example.demo.enums.AccountStatus;
import com.example.demo.enums.TransactionStatus;
import com.example.demo.enums.TransactionType;
import com.example.demo.exception.AccountNotActiveException;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.InsufficientBalanceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.AccountRepository;
import com.example.demo.repository.TransactionRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.interfaces.TransactionService;
import com.example.demo.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public TransactionResponse deposit(TransactionRequest request, String performedByEmail) {
        log.info("Deposit of {} to account: {}", request.amount(), request.sourceAccountNumber());

        Account account = getActiveAccount(request.sourceAccountNumber());
        User performer = getUser(performedByEmail);

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Transaction not allowed. Account is not active.");
        }

        BigDecimal balanceBefore = account.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(request.amount());

        account.setBalance(balanceAfter);
        accountRepository.save(account);

        Transaction transaction = buildTransaction(
                TransactionType.DEPOSIT, TransactionStatus.SUCCESS,
                request.amount(), balanceBefore, balanceAfter,
                request.description(), account, null, performer
        );

        Transaction saved = transactionRepository.save(transaction);
        log.info("Deposit successful — ref: {}", saved.getTransactionRef());
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public TransactionResponse withdraw(TransactionRequest request, String performedByEmail) {
        log.info("Withdrawal of {} from account: {}", request.amount(), request.sourceAccountNumber());

        Account account = getActiveAccount(request.sourceAccountNumber());
        User performer = getUser(performedByEmail);

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Transaction not allowed. Account is not active.");
        }

        // Sufficient balance check
        if (account.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientBalanceException(
                    String.format(ErrorMessages.ACCOUNT_INSUFFICIENT, account.getAccountNumber()));
        }

        checkMinimumBalance(account, request.amount());

        BigDecimal balanceBefore = account.getBalance();
        BigDecimal balanceAfter = balanceBefore.subtract(request.amount());

        account.setBalance(balanceAfter);
        accountRepository.save(account);

        Transaction transaction = buildTransaction(
                TransactionType.WITHDRAWAL, TransactionStatus.SUCCESS,
                request.amount(), balanceBefore, balanceAfter,
                request.description(), account, null, performer
        );

        Transaction saved = transactionRepository.save(transaction);
        log.info("Withdrawal successful — ref: {}", saved.getTransactionRef());
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public Page<TransactionResponse> getTransactions(int page, int size, String sortBy, String sortDir,
                                                     TransactionType type, TransactionStatus status, Long accountId) {

        log.info("Fetching transactions — page: {}, size: {}, type: {}, status: {}, accountId: {}",
                page, size, type, status, accountId);

        Sort sort = sortDir.equalsIgnoreCase(PaginationConstants.DEFAULT_SORT_DIR)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        // No filters
        if (type == null && status == null && accountId == null) {
            return transactionRepository.findAll(pageable).map(this::mapToResponse);
        }

        // Only type
        if (type != null && status == null && accountId == null) {
            return transactionRepository.findByType(type, pageable).map(this::mapToResponse);
        }

        // Only status
        if (type == null && status != null && accountId == null) {
            return transactionRepository.findByStatus(status, pageable).map(this::mapToResponse);
        }

        // Only account
        if (type == null && status == null && accountId != null) {
            return transactionRepository
                    .findBySourceAccountIdOrTargetAccountId(accountId, accountId, pageable)
                    .map(this::mapToResponse);
        }

        return transactionRepository.findAll((root, query, cb) -> {
            var predicates = cb.conjunction();

            if (type != null) {
                predicates = cb.and(predicates, cb.equal(root.get("type"), type));
            }
            if (status != null) {
                predicates = cb.and(predicates, cb.equal(root.get("status"), status));
            }
            if (accountId != null) {
                var sourceMatch = cb.equal(root.get("sourceAccount").get("id"), accountId);
                var targetMatch = cb.equal(root.get("targetAccount").get("id"), accountId);
                predicates = cb.and(predicates, cb.or(sourceMatch, targetMatch));
            }

            return predicates;
        }, pageable).map(this::mapToResponse);
    }

    @Override
    @Transactional
    public TransactionResponse transfer(TransactionRequest request, String performedByEmail) {
        log.info("Transfer of {} from: {} to: {}",
                request.amount(), request.sourceAccountNumber(), request.targetAccountNumber());

        // Same account check
        if (request.sourceAccountNumber().equals(request.targetAccountNumber())) {
            throw new DuplicateResourceException(ErrorMessages.SAME_ACCOUNT_TRANSFER);
        }

        Account source = getActiveAccount(request.sourceAccountNumber());
        Account target = getActiveAccount(request.targetAccountNumber());
        User performer = getUser(performedByEmail);

        if (source.getStatus() != AccountStatus.ACTIVE && target.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Transaction not allowed. Account is not active.");
        }

        // Sufficient balance check
        if (source.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientBalanceException(
                    String.format(ErrorMessages.ACCOUNT_INSUFFICIENT, source.getAccountNumber()));
        }

        // Minimum balance check
        checkMinimumBalance(source, request.amount());

        BigDecimal balanceBefore = source.getBalance();
        BigDecimal balanceAfter = balanceBefore.subtract(request.amount());

        source.setBalance(balanceAfter);
        target.setBalance(target.getBalance().add(request.amount()));

        accountRepository.save(source);
        accountRepository.save(target);

        Transaction transaction = buildTransaction(
                TransactionType.TRANSFER, TransactionStatus.SUCCESS,
                request.amount(), balanceBefore, balanceAfter,
                request.description(), source, target, performer
        );

        Transaction saved = transactionRepository.save(transaction);
        log.info("Transfer successful — ref: {}", saved.getTransactionRef());
        return mapToResponse(saved);
    }

    @Override
    public TransactionResponse getTransactionById(Long id) {
        log.info("Fetching transaction with id: {}", id);
        return transactionRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.TRANSACTION_NOT_FOUND, "id", id)));
    }

    @Override
    public TransactionResponse getTransactionByRef(String ref) {
        log.info("Fetching transaction with ref: {}", ref);
        return transactionRepository.findByTransactionRef(ref)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.TRANSACTION_NOT_FOUND, "ref", ref)));
    }

    private void checkMinimumBalance(Account account, BigDecimal amount) {
        BigDecimal balanceAfter = account.getBalance().subtract(amount);
        if (balanceAfter.compareTo(account.getMinimumBalance()) < 0) {
            throw new InsufficientBalanceException(
                    String.format(ErrorMessages.MINIMUM_BALANCE_REQUIRED,
                            account.getMinimumBalance(), account.getAccountNumber()));
        }
    }

    private Account getActiveAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.ACCOUNT_NOT_FOUND, "number", accountNumber)));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountNotActiveException(
                    String.format(ErrorMessages.ACCOUNT_NOT_ACTIVE, accountNumber));
        }
        return account;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.USER_NOT_FOUND, "email", email)));
    }

    private Transaction buildTransaction(
            TransactionType type, TransactionStatus status,
            BigDecimal amount, BigDecimal balanceBefore, BigDecimal balanceAfter,
            String description, Account source, Account target, User performer) {

        return Transaction.builder()
                .transactionRef(CodeGenerator.generateTransactionRef())
                .type(type)
                .status(status)
                .amount(amount)
                .balanceBefore(balanceBefore)
                .balanceAfter(balanceAfter)
                .description(description)
                .sourceAccount(source)
                .targetAccount(target)
                .performedBy(performer)
                .build();
    }

    private TransactionResponse mapToResponse(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getTransactionRef(),
                t.getType(),
                t.getStatus(),
                t.getAmount(),
                t.getBalanceBefore(),
                t.getBalanceAfter(),
                t.getDescription(),
                t.getSourceAccount() != null ? t.getSourceAccount().getAccountNumber() : null,
                t.getTargetAccount() != null ? t.getTargetAccount().getAccountNumber() : null,
                t.getPerformedBy().getFirstName() + " " + t.getPerformedBy().getLastName(),
                t.getCreatedAt()
        );
    }
}