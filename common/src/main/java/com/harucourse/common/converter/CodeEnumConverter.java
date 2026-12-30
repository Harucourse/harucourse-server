package com.harucourse.common.converter;

import jakarta.persistence.AttributeConverter;

import com.harucourse.common.code.CodeEnum;

/** CodeEnum과 DB 문자열 변환, 도메인마다 상속해서 사용 */
public abstract class CodeEnumConverter<E extends Enum<E> & CodeEnum> implements AttributeConverter<E, String> {

    private final Class<E> type;

    // 변환할 enum 지정
    protected CodeEnumConverter(Class<E> type) {

        this.type = type;
    }

    /** DB에는 코드만 저장, 값이 없으면 null */
    @Override
    public String convertToDatabaseColumn(E value) {

        return value == null ? null : value
                .getCode();
    }

    /** DB의 모르는 코드는 예외 */
    @Override
    public E convertToEntityAttribute(String code) {

        return code == null ? null : CodeEnum
                .of(
                        type,
                        code
                );
    }
}
