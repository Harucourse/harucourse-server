package com.harucourse.global.web;

import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;

import com.harucourse.common.code.CodeEnum;

/** 주소와 쿼리의 코드 문자열을 CodeEnum으로 변환, 모르는 코드는 400 */
public class CodeEnumConverterFactory implements ConverterFactory<String, CodeEnum> {

    /** 대상 enum에 맞는 변환기 */
    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public <T extends CodeEnum> Converter<String, T> getConverter(Class<T> targetType) {

        return source -> source
                .isBlank() ? null : (T) CodeEnum
                        .of(
                                (Class) targetType,
                                source
                        );
    }
}
