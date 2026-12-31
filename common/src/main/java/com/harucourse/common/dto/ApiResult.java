package com.harucourse.common.dto;

/** 모든 API가 함께 쓰는 응답, 성공이면 data, 실패면 error */
public record ApiResult<T>(
        boolean success,
        T data,
        Error error
) {

    /** 데이터가 있는 성공 */
    public static <T> ApiResult<T> success(T data) {

        return new ApiResult<>(
                true,
                data,
                null
        );
    }

    /** 데이터가 없는 성공 */
    public static ApiResult<Void> successNoContent() {

        return success(null);
    }

    /** 실패 */
    public static ApiResult<Void> fail(
            String errorCode,
            String message
    ) {

        return new ApiResult<>(
                false,
                null,
                new Error(
                        errorCode,
                        message
                )
        );
    }

    /** 실패 이유 */
    public record Error(
            String errorCode,
            String message
    ) {
    }
}
