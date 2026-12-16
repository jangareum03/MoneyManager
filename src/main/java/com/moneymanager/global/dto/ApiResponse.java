package com.moneymanager.global.dto;

import com.moneymanager.global.enums.ErrorCode;

import java.util.List;

/**
 * <p>
 * 패키지이름    : com.moneymanager.global.domain.dto.response<br>
 * 파일이름       : ApiResponse<br>
 * 작성자          : areum Jang<br>
 * 생성날짜       : 2026-10-28<br>
 * 역할             : API 결과 정보를 담은 응답 클래스
 * </p>
 */
public record ApiResponse<T>(
        String message,

        String next,
        T data,

        ErrorCode code,
        List<FieldError> errors
) {

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(message, null, data, null, null);
    }

    public static <T> ApiResponse<T> next(String message, String url, T data) {
        return new ApiResponse<>(message, url, data, null, null);
    }

    public static <T> ApiResponse<T> failure(ErrorCode code, String message) {
        return new ApiResponse<>(message, null, null, code, null);
    }

    public static <T> ApiResponse<T> validateFailure(ErrorCode code, String message, List<FieldError> errors) {
        return new ApiResponse<>(message, null, null, code, errors);
    }

}