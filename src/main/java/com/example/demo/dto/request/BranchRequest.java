package com.example.demo.dto.request;

import com.example.demo.embedded.Address;
import jakarta.validation.constraints.*;

public record BranchRequest(

        @NotBlank(message = "Branch name is required")
        String branchName,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Invalid phone number")
        String phoneNumber,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotNull(message = "Address is required")
        Address address,

        Long managerId
) {}