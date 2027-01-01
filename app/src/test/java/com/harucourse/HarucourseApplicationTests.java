package com.harucourse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.harucourse.sample.entity.Sample;
import com.harucourse.sample.type.SampleStatus;
import com.harucourse.testsupport.MySqlTestConfiguration;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
@Import(MySqlTestConfiguration.class)
@DisplayName("모든 모듈을 합친 서버")
class HarucourseApplicationTests {

    private static final DateTimeFormatter MYSQL_TIME = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private EntityManager entityManager;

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

    @ParameterizedTest
    @CsvSource({
            "SAMPLE_INVALID, 400, 잘못된 값입니다.",
            "SAMPLE_UNAUTHORIZED, 401, 로그인이 필요합니다.",
            "SAMPLE_FORBIDDEN, 403, 권한이 없습니다.",
            "SAMPLE_NOT_FOUND, 404, 찾을 수 없습니다.",
            "SAMPLE_CONFLICT, 409, 이미 처리했습니다.",
            "SAMPLE_REJECTED, 422, 더 만들 수 없습니다."
    })
    @DisplayName("업무 예외는 종류별 HTTP 상태와 공통 오류 응답")
    void mapsBusinessErrorToStatus(
            String code,
            int expectedStatus,
            String message
    ) throws Exception {

        mockMvc
                .perform(get(
                        "/api/samples/errors/{code}",
                        code
                ))
                .andExpect(status()
                        .is(expectedStatus))
                .andExpect(jsonPath("$.success")
                        .value(false))
                .andExpect(jsonPath("$.data")
                        .isEmpty())
                .andExpect(jsonPath("$.error.errorCode")
                        .value(code))
                .andExpect(jsonPath("$.error.message")
                        .value(message));
    }

    @Test
    @DisplayName("JSON의 enum은 코드로 주고받음")
    void exchangesEnumAsCode() throws Exception {

        mockMvc
                .perform(post("/api/samples")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "한강 산책", "status": "in-progress"}
                                """))
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.success")
                        .value(true))
                .andExpect(jsonPath("$.error")
                        .isEmpty())
                .andExpect(jsonPath("$.data.status")
                        .value("in-progress"));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            {"title": " ", "status": "done"}
            {"title": "한강 산책", "status": "unknown"}
            {"title": "한강 산책", "status": "DONE"}
            {"title": "한강 산책"
            """)
    @DisplayName("빈 값, 모르는 코드, 깨진 JSON은 400과 공통 오류 응답")
    void rejectsInvalidBody(String body) throws Exception {

        mockMvc
                .perform(post("/api/samples")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status()
                        .isBadRequest())
                .andExpect(jsonPath("$.error.errorCode")
                        .value("BAD_REQUEST"))
                .andExpect(jsonPath("$.error.message")
                        .isNotEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "in-progress, IN_PROGRESS",
            "'', none"
    })
    @DisplayName("쿼리의 코드는 enum, 빈 값은 null")
    void convertsQueryCode(
            String code,
            String expected
    ) throws Exception {

        mockMvc
                .perform(get("/api/samples")
                        .param(
                                "status",
                                code
                        ))
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.data")
                        .value(expected));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "unknown",
            "IN_PROGRESS"
    })
    @DisplayName("쿼리의 모르는 코드와 enum 이름은 400")
    void rejectsUnknownQueryCode(String code) throws Exception {

        mockMvc
                .perform(get("/api/samples")
                        .param(
                                "status",
                                code
                        ))
                .andExpect(status()
                        .isBadRequest())
                .andExpect(jsonPath("$.error.errorCode")
                        .value("BAD_REQUEST"));
    }

    @Test
    @DisplayName("없는 주소는 404와 공통 오류 응답")
    void returnsCommonBodyForUnknownPath() throws Exception {

        mockMvc
                .perform(get("/api/nothing"))
                .andExpect(status()
                        .isNotFound())
                .andExpect(jsonPath("$.error.errorCode")
                        .value("NOT_FOUND"));
    }

    @Test
    @DisplayName("예상하지 못한 예외는 500, 내부 메시지 미노출")
    void hidesUnexpectedError() throws Exception {

        mockMvc
                .perform(get("/api/samples/unexpected"))
                .andExpect(status()
                        .isInternalServerError())
                .andExpect(jsonPath("$.error.errorCode")
                        .value("INTERNAL_SERVER_ERROR"))
                .andExpect(content()
                        .string(not(containsString("SELECT"))));
    }

    @Test
    @DisplayName("Swagger 문서에 API 설명, 공통 응답, enum 코드 표시")
    void documentsApis() throws Exception {

        mockMvc
                .perform(get("/v3/api-docs"))
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.info.title")
                        .value("하루코스 API"))
                .andExpect(jsonPath("$.servers[0].url")
                        .value("/"))
                .andExpect(jsonPath("$.paths['/api/samples'].post.summary")
                        .value("시험용 값 저장"))
                .andExpect(jsonPath("$.paths['/api/samples'].post.responses['200'].content['application/json'].schema['$ref']")
                        .value("#/components/schemas/ApiResultSampleRequest"))
                .andExpect(jsonPath("$.components.schemas.SampleRequest.properties.status.enum[0]")
                        .value("in-progress"));
    }

    @Test
    @DisplayName("Swagger 화면 열림")
    void opensSwaggerUi() throws Exception {

        mockMvc
                .perform(get("/swagger-ui/index.html"))
                .andExpect(status()
                        .isOk());
    }

    @Test
    @DisplayName("허용한 주소의 CORS 요청 통과")
    void allowsConfiguredOrigin() throws Exception {

        mockMvc
                .perform(options("/api/samples")
                        .header(
                                HttpHeaders.ORIGIN,
                                "http://localhost:3000"
                        )
                        .header(
                                HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD,
                                "POST"
                        ))
                .andExpect(status()
                        .isOk())
                .andExpect(header()
                        .string(
                                HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                                "http://localhost:3000"
                        ));
    }

    @Test
    @DisplayName("허용하지 않은 주소의 CORS 요청 거절")
    void rejectsUnknownOrigin() throws Exception {

        mockMvc
                .perform(options("/api/samples")
                        .header(
                                HttpHeaders.ORIGIN,
                                "https://evil.example"
                        )
                        .header(
                                HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD,
                                "POST"
                        ))
                .andExpect(status()
                        .isForbidden())
                .andExpect(header()
                        .doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    @Test
    @DisplayName("Entity의 시각은 UTC, enum은 코드로 저장")
    void storesUtcTimeAndCode() {

        // given
        Sample sample = Sample
                .builder()
                .status(SampleStatus.IN_PROGRESS)
                .build();

        // when
        entityManager
                .persist(sample);
        entityManager
                .flush();

        // then
        assertThat(sample
                .getUpdatedAt())
                .isEqualTo(sample
                        .getCreatedAt());
        assertThat(column(
                sample,
                "created_at"
        ))
                .isEqualTo(LocalDateTime
                        .ofInstant(
                                sample
                                        .getCreatedAt(),
                                ZoneOffset.UTC
                        )
                        .format(MYSQL_TIME));
        assertThat(column(
                sample,
                "status"
        ))
                .isEqualTo("in-progress");
    }

    @Test
    @DisplayName("변경하면 바꾼 시각만 갱신, 다시 읽어도 같은 값")
    void updatesOnlyUpdatedAt() {

        // given
        Sample sample = Sample
                .builder()
                .build();
        entityManager
                .persist(sample);
        entityManager
                .flush();
        Instant createdAt = sample
                .getCreatedAt();

        // when
        sample
                .complete();
        entityManager
                .flush();
        entityManager
                .clear();
        Sample found = entityManager
                .find(
                        Sample.class,
                        sample
                                .getId()
                );

        // then
        assertThat(found
                .getCreatedAt())
                .isEqualTo(createdAt);
        assertThat(found
                .getUpdatedAt())
                .isAfter(createdAt);
        assertThat(found
                .getStatus())
                .isEqualTo(SampleStatus.DONE);
    }

    @Test
    @DisplayName("DB의 모르는 코드는 null 대신 예외")
    void rejectsUnknownStoredCode() {

        // given
        Sample sample = Sample
                .builder()
                .status(SampleStatus.DONE)
                .build();
        entityManager
                .persist(sample);
        entityManager
                .flush();
        entityManager
                .clear();
        jdbcClient
                .sql("UPDATE samples SET status = 'unknown' WHERE id = :id")
                .param(
                        "id",
                        sample
                                .getId()
                )
                .update();

        // when, then
        assertThatThrownBy(() -> entityManager
                .find(
                        Sample.class,
                        sample
                                .getId()
                ))
                .hasStackTraceContaining("unknown SampleStatus code");
    }

    // 시간대 변환 없이 DB에 저장된 글자 그대로 조회
    private String column(
            Sample sample,
            String name
    ) {

        return jdbcClient
                .sql("SELECT CAST(" + name + " AS CHAR) FROM samples WHERE id = :id")
                .param(
                        "id",
                        sample
                                .getId()
                )
                .query(String.class)
                .single();
    }
}
