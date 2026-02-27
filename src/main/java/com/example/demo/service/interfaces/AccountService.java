package com.example.demo.service.interfaces;

import com.example.demo.dto.request.AccountRequest;
import com.example.demo.dto.response.AccountResponse;
import com.example.demo.enums.AccountStatus;
import com.example.demo.enums.AccountType;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AccountService {

    AccountResponse createAccount(AccountRequest request);

    AccountResponse getAccountById(Long id);

    AccountResponse getAccountByNumber(String accountNumber);

    Page<AccountResponse> getAccounts(int page, int size, String sortBy, String sortDir,
                                      AccountStatus status, AccountType type);

    List<AccountResponse> getAccountsByCustomerId(Long customerId);

    AccountResponse updateAccount(Long id, AccountRequest request);

    void updateAccountStatus(Long id, AccountStatus status);

    void deleteAccount(Long id);
}