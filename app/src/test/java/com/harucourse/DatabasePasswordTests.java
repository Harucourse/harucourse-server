package com.harucourse;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.env.MockEnvironment;

@DisplayName("서버 시작 전 DB 비밀번호 확인")
class DatabasePasswordTests {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    @DisplayName("없거나 비면 변수 이름을 알려 주며 중단")
    void rejectsMissingPassword(String password) {

        MockEnvironment environment = new MockEnvironment();

        if (password != null) {
            environment
                    .setProperty(
                            "spring.datasource.password",
                            password
                    );
        }

        assertThatIllegalStateException()
                .isThrownBy(() -> HarucourseApplication
                        .requireDatabasePassword(environment))
                .withMessageContaining("DB_PASSWORD");
    }

    @Test
    @DisplayName("값이 있으면 통과")
    void acceptsPassword() {

        MockEnvironment environment = new MockEnvironment()
                .withProperty(
                        "spring.datasource.password",
                        "test"
                );

        assertThatCode(() -> HarucourseApplication
                .requireDatabasePassword(environment))
                .doesNotThrowAnyException();
    }
}
