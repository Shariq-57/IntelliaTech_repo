package com.example.demo.constants;

import java.math.BigDecimal;

public final class AppConstants {

    private AppConstants() {
    }

    // Account Prefixes
    public static final String ACCOUNT_PREFIX = "ACC-";
    public static final String CUSTOMER_PREFIX = "CUS-";
    public static final String TRANSACTION_PREFIX = "TXN-";
    public static final String LOAN_PREFIX = "LN-";
    public static final String BRANCH_PREFIX = "BRN-";
    public static final String CARD_PREFIX = "CRD-";
    public static final String REPAYMENT_PREFIX = "REP-";

    // Account Rules
    public static final BigDecimal MIN_BALANCE = new BigDecimal("500.00");
    public static final BigDecimal MIN_BALANCE_CURRENT = new BigDecimal("2000.00");
    public static final BigDecimal MIN_BALANCE_FIXED   = new BigDecimal("1000.00");

}