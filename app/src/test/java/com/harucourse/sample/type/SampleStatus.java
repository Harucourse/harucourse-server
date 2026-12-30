package com.harucourse.sample.type;

import com.harucourse.common.code.CodeEnum;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 공통 코드 시험용 enum */
@Getter
@RequiredArgsConstructor
public enum SampleStatus implements CodeEnum {

    IN_PROGRESS("in-progress", "진행 중"),
    DONE("done", "완료");

    private final String code;

    private final String label;
}
