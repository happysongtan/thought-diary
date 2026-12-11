package com.soonja.thought_diary.global.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.soonja.thought_diary.global.exception.ErrorCode;

import java.util.List;

public record ApiResponse<T>(boolean success, T data, ErrorDetail error) {

    // 성공 (데이터 있음)
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null);
    }

    // 성공 (데이터 없음: 삭제 등)
    public static ApiResponse<Void> ok() {
        return new ApiResponse<>(true, null, null);
    }

    // 실패
    public static ApiResponse<Void> fail(ErrorCode errorCode) {
        return fail(errorCode, errorCode.getMessage());
    }

    public static ApiResponse<Void> fail(ErrorCode errorCode, String message) {
        return new ApiResponse<>(false, null, new ErrorDetail(errorCode.name(), message, List.of()));
    }

    // 실패 (입력값 검증: 필드별 에러 포함)
    public static ApiResponse<Void> fail(ErrorCode errorCode, List<FieldErrorDetail> fields) {
        return new ApiResponse<>(false, null, new ErrorDetail(errorCode.name(), errorCode.getMessage(), fields));
    }

    public record ErrorDetail(
            String code,
            String message,
            @JsonInclude(JsonInclude.Include.NON_EMPTY) List<FieldErrorDetail> fields
    ) {
    }

    public record FieldErrorDetail(String field, String reason) {
    }
}
