package com.example.demo.exception;

public class LoanNotApprovableException extends RuntimeException {

    public LoanNotApprovableException(String loanNumber) {
        super(loanNumber);
    }
}