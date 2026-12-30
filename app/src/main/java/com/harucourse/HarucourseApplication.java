package com.harucourse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** 모든 모듈을 묶어 실행하는 서버 */
@SpringBootApplication
public class HarucourseApplication {

    /** 서버 시작 */
    public static void main(String[] args) {

        SpringApplication
                .run(
                        HarucourseApplication.class,
                        args
                );
    }
}
