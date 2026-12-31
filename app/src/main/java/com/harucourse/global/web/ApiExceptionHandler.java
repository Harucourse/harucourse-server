package com.harucourse.global.web;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.harucourse.common.code.ErrorCode;
import com.harucourse.common.dto.ApiResult;
import com.harucourse.common.exception.BusinessException;

import lombok.extern.slf4j.Slf4j;

/** 모든 API의 예외를 HTTP 상태와 공통 응답으로 변환 */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    /** 도메인이 던진 업무 예외 */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResult<Void>> business(BusinessException exception) {

        ErrorCode errorCode = exception
                .getErrorCode();
        HttpStatus status = switch (errorCode
                .kind()) {
            case INVALID -> HttpStatus.BAD_REQUEST;
            case UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case REJECTED -> HttpStatus.UNPROCESSABLE_CONTENT;
        };

        return ResponseEntity
                .status(status)
                .body(ApiResult
                        .fail(
                                errorCode
                                        .name(),
                                errorCode
                                        .message()
                        ));
    }

    /** 예상하지 못한 예외, 내부 내용은 로그에만 기록 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResult<Void>> unexpected(Exception exception) {

        log
                .error(
                        "unexpected error",
                        exception
                );

        return ResponseEntity
                .internalServerError()
                .body(ApiResult
                        .fail(
                                HttpStatus.INTERNAL_SERVER_ERROR
                                        .name(),
                                "잠시 후 다시 시도해 주세요."
                        ));
    }

    // 잘못된 JSON, 없는 주소, 검증 실패처럼 Spring이 만든 예외의 응답 형식 통일
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception,
            Object body,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {

        if (status
                .is5xxServerError()) {
            log
                    .error(
                            "unexpected error",
                            exception
                    );
        }

        return super
                .handleExceptionInternal(
                        exception,
                        ApiResult
                                .fail(
                                        HttpStatus
                                                .valueOf(status
                                                        .value())
                                                .name(),
                                        message(exception)
                                ),
                        headers,
                        status,
                        request
                );
    }

    // 검증 실패는 첫 번째 필드의 이유, 나머지는 공통 문구
    private static String message(Exception exception) {

        if (exception instanceof BindException invalid) {
            FieldError error = invalid
                    .getFieldError();

            if (error != null && !error
                    .isBindingFailure()) {
                return error
                        .getField() + ": " + error
                                .getDefaultMessage();
            }
        }

        return "요청을 처리할 수 없습니다.";
    }
}
