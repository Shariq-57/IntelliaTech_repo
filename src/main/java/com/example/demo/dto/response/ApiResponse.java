package com.example.demo.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)  //Null fields not come in a response -- null fields response mein nahi aayenge
public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        int statusCode,
        LocalDateTime timestamp
) {

    // Success with data
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, message, data, HttpStatus.OK.value(), LocalDateTime.now());
    }

    // Success with custom status
    public static <T> ApiResponse<T> success(T data, String message, HttpStatus status) {
        return new ApiResponse<>(true, message, data, status.value(), LocalDateTime.now());
    }

    // Success without data (delete operations)
    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(true, message, null, HttpStatus.OK.value(), LocalDateTime.now());
    }

    // Error
    public static <T> ApiResponse<T> error(String message, int statusCode) {
        return new ApiResponse<>(false, message, null, statusCode, LocalDateTime.now());
    }
}