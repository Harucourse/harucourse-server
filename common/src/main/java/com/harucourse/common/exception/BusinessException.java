package com.harucourse.common.exception;

import com.harucourse.common.code.ErrorCode;

import lombok.Getter;

/** 업무 규칙에 따른 실패, 오류 응답은 app의 전역 처리기가 작성 */
@Getter
public class BusinessException extends RuntimeException {

    private final transient ErrorCode errorCode;

    /** 도메인의 오류 enum으로 생성 */
    public BusinessException(ErrorCode errorCode) {

        super(errorCode
                .message());
        this.errorCode = errorCode;
    }

    /** 원인 예외를 로그에 남겨야 할 때 사용 */
    public BusinessException(
            ErrorCode errorCode,
            Throwable cause
    ) {

        super(
                errorCode
                        .message(),
                cause
        );
        this.errorCode = errorCode;
    }
}
