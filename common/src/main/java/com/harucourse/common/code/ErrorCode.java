package com.harucourse.common.code;

import com.harucourse.common.type.ErrorKind;

/** 도메인 오류 enum의 공통 규격, enum 이름이 응답의 code */
public interface ErrorCode {

    /** 응답에 쓰는 오류 코드, enum이 자동 구현 */
    String name();

    /** HTTP 상태를 정하는 오류 종류 */
    ErrorKind kind();

    /** 사용자에게 보여 줄 문구 */
    String message();
}
