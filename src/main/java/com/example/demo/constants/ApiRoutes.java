package com.example.demo.constants;

public final class ApiRoutes {

    private ApiRoutes() {}

    public static final String API_V1 = "/api/v1";

    // Customers
    public static final String CUSTOMERS = API_V1 + "/customers";
    public static final String CUSTOMER_BY_ID = "/{id}";
    public static final String CUSTOMER_BY_CODE = "/code/{customerCode}";
    public static final String CUSTOMER_STATUS_UPDATE = "/{id}/status";
    public static final String GET_DELETED_CUSTOMER_ = "deleted";


    // Loans
    public static final String LOANS = API_V1 + "/loans";
    public static final String LOAN_BY_ID = "/{id}";
    public static final String LOAN_BY_NUMBER = "/number/{loanNumber}";
    public static final String LOAN_APPROVE = "/{id}/approve";
    public static final String LOAN_REJECT = "/{id}/reject";
    public static final String LOAN_CLOSE = "/{id}/close";

    // Transactions
    public static final String TRANSACTIONS = API_V1 + "/transactions";
    public static final String TRANSACTION_BY_ID = "/{id}";
    public static final String TRANSACTION_BY_REF = "/ref/{ref}";

    public static final String TRANSACTION_DEPOSIT = "/deposit";
    public static final String TRANSACTION_WITHDRAW = "/withdraw";
    public static final String TRANSACTION_TRANSFER = "/transfer";

    // User
    public static final String USERS = API_V1 + "/users";
    public static final String USER_BY_ID = "/{id}";
    public static final String USER_ACTIVATE = "/{id}/activate";
    public static final String USER_DEACTIVATE = "/{id}/deactivate";

    // Branches
    public static final String BRANCHES = API_V1 + "/branches";
    public static final String BRANCH_BY_ID = "/{id}";
    public static final String BRANCH_STATUS_UPDATE = "/{id}/status";
}