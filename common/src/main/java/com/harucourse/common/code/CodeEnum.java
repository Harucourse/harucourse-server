package com.harucourse.common.code;

import java.util.Arrays;

import com.fasterxml.jackson.annotation.JsonValue;

/** DB와 API에서 코드로 주고받는 enum의 공통 규격 */
public interface CodeEnum {

    /** DB와 JSON에 쓰는 값, 배포 뒤 변경 금지 */
    @JsonValue
    String getCode();

    /** 화면에 보여 줄 이름 */
    String getLabel();

    /** 코드에 맞는 enum, 모르는 코드는 null 대신 예외 */
    static <E extends Enum<E> & CodeEnum> E of(
            Class<E> type,
            String code
    ) {

        return Arrays
                .stream(type
                        .getEnumConstants())
                .filter(value -> value
                        .getCode()
                        .equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("unknown " + type
                        .getSimpleName() + " code"));
    }
}
