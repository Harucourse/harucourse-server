package com.harucourse.global.web;

import org.springframework.core.convert.ConversionFailedException;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.TypeDescriptor;

import lombok.RequiredArgsConstructor;

/**
 * 변환 실패를 그대로 400으로 끝내는 요청 값 변환
 * Spring은 ConversionFailedException을 받으면 enum 이름으로 다시 찾으므로 다른 예외로 교체
 */
@RequiredArgsConstructor
public class StrictConversionService implements ConversionService {

    private final ConversionService delegate;

    /** 원래 변환기의 지원 여부 */
    @Override
    public boolean canConvert(
            Class<?> sourceType,
            Class<?> targetType
    ) {

        return delegate
                .canConvert(
                        sourceType,
                        targetType
                );
    }

    /** 원래 변환기의 지원 여부 */
    @Override
    public boolean canConvert(
            TypeDescriptor sourceType,
            TypeDescriptor targetType
    ) {

        return delegate
                .canConvert(
                        sourceType,
                        targetType
                );
    }

    /** 변환 실패는 IllegalArgumentException */
    @Override
    public <T> T convert(
            Object source,
            Class<T> targetType
    ) {

        try {
            return delegate
                    .convert(
                            source,
                            targetType
                    );
        } catch (ConversionFailedException exception) {
            throw new IllegalArgumentException(
                    "conversion failed",
                    exception
            );
        }
    }

    /** 변환 실패는 IllegalArgumentException */
    @Override
    public Object convert(
            Object source,
            TypeDescriptor sourceType,
            TypeDescriptor targetType
    ) {

        try {
            return delegate
                    .convert(
                            source,
                            sourceType,
                            targetType
                    );
        } catch (ConversionFailedException exception) {
            throw new IllegalArgumentException(
                    "conversion failed",
                    exception
            );
        }
    }
}
