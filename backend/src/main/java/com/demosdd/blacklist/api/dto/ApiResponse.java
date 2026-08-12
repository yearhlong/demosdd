package com.demosdd.blacklist.api.dto;

public record ApiResponse<T>(boolean success, T data, ErrorBody error) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static <T> ApiResponse<T> fail(ErrorBody error) {
        return new ApiResponse<>(false, null, error);
    }
}
