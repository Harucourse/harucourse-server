package com.harucourse.sample.converter;

import jakarta.persistence.Converter;

import com.harucourse.common.converter.CodeEnumConverter;
import com.harucourse.sample.type.SampleStatus;

/** 시험용 enum의 DB 변환 */
@Converter(autoApply = true)
public class SampleStatusConverter extends CodeEnumConverter<SampleStatus> {

    /** 대상 enum 지정 */
    public SampleStatusConverter() {

        super(SampleStatus.class);
    }
}
