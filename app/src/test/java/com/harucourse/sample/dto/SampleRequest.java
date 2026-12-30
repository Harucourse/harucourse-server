package com.harucourse.sample.dto;

import jakarta.validation.constraints.NotBlank;

import com.harucourse.sample.type.SampleStatus;

/** 시험용 요청과 응답 */
public record SampleRequest(
        @NotBlank String title,
        SampleStatus status
) {
}
