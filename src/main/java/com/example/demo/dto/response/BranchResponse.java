package com.example.demo.dto.response;

import com.example.demo.embedded.Address;
import com.example.demo.enums.BranchStatus;

import java.time.LocalDateTime;

public record BranchResponse(
        Long id,
        String branchCode,
        String branchName,
        String phoneNumber,
        String email,
        BranchStatus status,
        Address address,
        String managerName,
        LocalDateTime createdAt
) {}