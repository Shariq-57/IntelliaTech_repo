package com.example.demo.util;

import com.example.demo.constants.AppConstants;

import java.util.UUID;

public final class CodeGenerator {

    private CodeGenerator() {
    }

    // ACC-A1B2C3D4E5
    public static String generateAccountNumber() {
        return AppConstants.ACCOUNT_PREFIX + extractUUID(10);
    }

    // CUS-A1B2C3D4
    public static String generateCustomerCode() {
        return AppConstants.CUSTOMER_PREFIX + extractUUID(8);
    }

    // TXN-A1B2C3D4
    public static String generateTransactionRef() {
        return AppConstants.TRANSACTION_PREFIX + extractUUID(8);
    }

    // LN-A1B2C3D4
    public static String generateLoanNumber() {
        return AppConstants.LOAN_PREFIX + extractUUID(8);
    }

    // BRN-A1B2C3
    public static String generateBranchCode() {
        return AppConstants.BRANCH_PREFIX + extractUUID(6);
    }

    // Generate UUID
    private static String extractUUID(int length) {
        return UUID.randomUUID().toString().replace("-", "")   // dashes hatao
                .substring(0, length).toUpperCase();     // uppercase karo
    }
}