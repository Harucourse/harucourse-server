package com.harucourse.common.dto;

/** 모든 API가 함께 쓰는 오류 응답 */
public record ErrorBody(
        String code,
        String message
) {
}
