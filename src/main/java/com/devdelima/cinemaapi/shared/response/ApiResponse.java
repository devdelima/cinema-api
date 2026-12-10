package com.devdelima.cinemaapi.shared.response;

import org.springframework.http.HttpStatus;

import java.time.Instant;

public record ApiResponse<T>(
        Instant timestamp,
        HttpStatus status,
        String message,
        String path,
        T data
) {

    public static <T> ApiResponse<T> success(HttpStatus status, String message, String path, T data) {
        return new ApiResponse<>(Instant.now(), status, message, path, data);
    }
}
