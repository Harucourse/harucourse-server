package com.harucourse.testsupport;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mysql.MySQLContainer;

/** 테스트용 MySQL 연결, 운영과 같은 버전 사용 */
@TestConfiguration(proxyBeanMethods = false)
public class MySqlTestConfiguration {

    // 테스트가 함께 쓰는 MySQL 컨테이너
    @Bean
    @ServiceConnection
    MySQLContainer mysql() {

        return new MySQLContainer("mysql:8.4");
    }
}
