package com.example.demo.dto.response;

import com.example.demo.embedded.Address;
import com.example.demo.enums.CustomerStatus;
import com.example.demo.enums.Gender;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String customerCode,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String nationalId,
        LocalDate dateOfBirth,
        Gender gender,
        CustomerStatus status,
        Address address,
        LocalDateTime createdAt
) {}