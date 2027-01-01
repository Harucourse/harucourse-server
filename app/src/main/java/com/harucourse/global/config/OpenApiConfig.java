package com.harucourse.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

/** Swagger 문서의 제목과 공통 안내 */
@Configuration
public class OpenApiConfig {

    /** 서버 주소는 문서를 연 주소와 같게 사용, HTTPS 프록시 뒤에서도 호출 가능 */
    @Bean
    public OpenAPI openApi() {

        return new OpenAPI()
                .info(new Info()
                        .title("하루코스 API")
                        .version("v1")
                        .description("""
                                모든 응답은 `success`, `data`, `error` 형식입니다.
                                실패하면 `success`가 `false`이고 `error`에 `errorCode`와 `message`가 들어갑니다.
                                """))
                .addServersItem(new Server()
                        .url("/"));
    }
}
