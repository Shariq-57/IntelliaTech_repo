package com.example.demo.service.interfaces;

import com.example.demo.dto.request.TransactionRequest;
import com.example.demo.dto.response.TransactionResponse;
import com.example.demo.enums.TransactionStatus;
import com.example.demo.enums.TransactionType;
import org.springframework.data.domain.Page;

public interface TransactionService {

    TransactionResponse deposit(TransactionRequest request, String performedByEmail);

    TransactionResponse withdraw(TransactionRequest request, String performedByEmail);

    TransactionResponse transfer(TransactionRequest request, String performedByEmail);

    TransactionResponse getTransactionById(Long id);

    TransactionResponse getTransactionByRef(String ref);

    Page<TransactionResponse> getTransactions(int page, int size, String sortBy, String sortDir,
                                              TransactionType type, TransactionStatus status, Long accountId);
}