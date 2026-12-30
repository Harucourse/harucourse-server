package com.harucourse;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

import com.harucourse.testsupport.MySqlTestConfiguration;

@SpringBootTest
@Import(MySqlTestConfiguration.class)
@DisplayName("모든 모듈을 합친 서버")
class HarucourseApplicationTests {

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    @DisplayName("운영과 같은 MySQL 8.4에 연결해 시작")
    void startsWithMySql() {

        String version = jdbcClient
                .sql("SELECT VERSION()")
                .query(String.class)
                .single();

        assertThat(version)
                .startsWith("8.4.");
    }
}
