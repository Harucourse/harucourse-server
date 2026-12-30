package com.harucourse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

/** 모든 모듈을 묶어 실행하는 서버 */
@SpringBootApplication
public class HarucourseApplication {

    /** 서버 시작, DB 비밀번호가 없으면 접속 전에 중단 */
    public static void main(String[] args) {

        SpringApplication application = new SpringApplication(HarucourseApplication.class);
        application
                .addInitializers(context -> requireDatabasePassword(context
                        .getEnvironment()));
        application
                .run(args);
    }

    // 테스트는 main을 거치지 않으므로 .env 없이도 실행 가능
    static void requireDatabasePassword(Environment environment) {

        if (!StringUtils
                .hasText(environment
                        .getProperty("spring.datasource.password"))) {
            throw new IllegalStateException("DB_PASSWORD가 없습니다. scripts/env.sh init을 먼저 실행하세요.");
        }
    }
}
