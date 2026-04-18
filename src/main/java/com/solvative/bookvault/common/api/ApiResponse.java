package com.solvative.bookvault.common.api;

import java.time.Instant;

public record ApiResponse<T>(T data, ApiError error, Instant timestamp) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data, null, Instant.now());
    }

    public static <T> ApiResponse<T> failure(ApiError error) {
        return new ApiResponse<>(null, error, Instant.now());
    }
}
