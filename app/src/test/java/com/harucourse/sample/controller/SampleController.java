package com.harucourse.sample.controller;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.harucourse.common.dto.ApiResult;
import com.harucourse.common.exception.BusinessException;
import com.harucourse.sample.dto.SampleRequest;
import com.harucourse.sample.type.SampleErrorCode;
import com.harucourse.sample.type.SampleStatus;

import io.swagger.v3.oas.annotations.Operation;

/** 전역 처리 시험용 API, 테스트에서만 등록 */
@RestController
@RequestMapping("/api/samples")
public class SampleController {

    /** 받은 값을 그대로 응답 */
    @Operation(summary = "시험용 값 저장")
    @PostMapping
    public ApiResult<SampleRequest> echo(@Valid @RequestBody SampleRequest request) {

        return ApiResult
                .success(request);
    }

    /** 쿼리의 상태 코드, 없거나 비면 none */
    @GetMapping
    public ApiResult<String> status(@RequestParam(required = false) SampleStatus status) {

        return ApiResult
                .success(status == null ? "none" : status
                        .name());
    }

    /** 지정한 업무 예외 발생 */
    @GetMapping("/errors/{errorCode}")
    public void fail(@PathVariable SampleErrorCode errorCode) {

        throw new BusinessException(errorCode);
    }

    /** 예상하지 못한 예외 발생 */
    @GetMapping("/unexpected")
    public void failUnexpectedly() {

        throw new IllegalStateException("SELECT secret FROM samples");
    }
}
