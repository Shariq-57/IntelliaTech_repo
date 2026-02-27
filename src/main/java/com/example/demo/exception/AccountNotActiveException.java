package com.example.demo.exception;

public class AccountNotActiveException extends RuntimeException {
    public AccountNotActiveException(String accountNumber) {
        super(accountNumber);
    }
}