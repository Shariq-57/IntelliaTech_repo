package com.example.demo.constants;

public final class ErrorMessages {

    private ErrorMessages() {
    }

    // USER
    public static final String USER_NOT_FOUND = "User not found with %s: '%s'";
    public static final String USER_EMAIL_EXISTS = "Email already exists: %s";
    public static final String USER_PHONE_EXISTS = "Phone number already exists: %s";
    public static final String USER_INACTIVE = "User account is inactive";
    public static final String USER_INVALID_CREDS = "Invalid email or password";

    // CUSTOMER
    public static final String CUSTOMER_NOT_FOUND = "Customer not found with %s: '%s'";
    public static final String CUSTOMER_EMAIL_EXISTS = "Customer email already exists: %s";
    public static final String CUSTOMER_PHONE_EXISTS = "Customer phone number already exists: %s";
    public static final String CUSTOMER_NID_EXISTS = "National ID already exists: %s";

    // BRANCH
    public static final String BRANCH_NOT_FOUND = "Branch not found with %s: '%s'";
    public static final String BRANCH_EMAIL_EXISTS = "Branch email already exists: %s";
    public static final String BRANCH_PHONE_EXISTS = "Branch phone number already exists: %s";
    public static final String BRANCH_STATUS = "Branch status is not actice: %s";


    // ACCOUNT
    public static final String ACCOUNT_NOT_FOUND = "Account not found with %s: '%s'";
    public static final String ACCOUNT_NOT_ACTIVE = "Account is not active: %s";
    public static final String ACCOUNT_INSUFFICIENT = "Insufficient balance in account: %s";
    public static final String ACCOUNT_NUMBER_EXISTS = "Account number already exists: %s";

    // TRANSACTION
    public static final String TRANSACTION_NOT_FOUND = "Transaction not found with %s: '%s'";
    public static final String TRANSACTION_FAILED = "Transaction failed for account: %s";

    // LOAN
    public static final String LOAN_NOT_FOUND = "Loan not found with %s: '%s'";
    public static final String LOAN_NOT_APPROVABLE = "Loan cannot be approved in current state: %s";
    public static final String LOAN_ALREADY_ACTIVE = "Loan is already active: %s";

    // GENERAL
    public static final String ACCESS_DENIED = "You don't have permission to access this resource";
    public static final String VALIDATION_FAILED = "Validation failed";
    public static final String SOMETHING_WENT_WRONG = "Something went wrong. Please try again later.";
    public static final String INVALID_PARAM = "Invalid value '%s' for parameter '%s'";

    // Transfer
    public static final String SAME_ACCOUNT_TRANSFER    = "Source and target account cannot be same";

    // Minimum balance
    public static final String MINIMUM_BALANCE_REQUIRED =
            "Transaction would branch minimum balance of %s in account: %s";

    // Account
    public static final String INITIAL_DEPOSIT_TOO_LOW =
            "Initial deposit must be at least %s for %s account";

}