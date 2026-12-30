package com.harucourse.sample.type;

import com.harucourse.common.code.ErrorCode;
import com.harucourse.common.type.ErrorKind;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

/** 오류 종류마다 하나씩 둔 시험용 오류 */
@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum SampleErrorCode implements ErrorCode {

    SAMPLE_INVALID(ErrorKind.INVALID, "잘못된 값입니다."),
    SAMPLE_UNAUTHORIZED(ErrorKind.UNAUTHORIZED, "로그인이 필요합니다."),
    SAMPLE_FORBIDDEN(ErrorKind.FORBIDDEN, "권한이 없습니다."),
    SAMPLE_NOT_FOUND(ErrorKind.NOT_FOUND, "찾을 수 없습니다."),
    SAMPLE_CONFLICT(ErrorKind.CONFLICT, "이미 처리했습니다."),
    SAMPLE_REJECTED(ErrorKind.REJECTED, "더 만들 수 없습니다.");

    private final ErrorKind kind;

    private final String message;
}
