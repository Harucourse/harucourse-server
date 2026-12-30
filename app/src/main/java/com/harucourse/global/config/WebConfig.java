package com.harucourse.global.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.ConversionService;
import org.springframework.format.FormatterRegistry;
import org.springframework.validation.Validator;
import org.springframework.web.bind.support.ConfigurableWebBindingInitializer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.harucourse.global.web.CodeEnumConverterFactory;
import com.harucourse.global.web.StrictConversionService;

import lombok.RequiredArgsConstructor;

/** 모든 API에 적용하는 입력 변환과 CORS */
@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(CorsProperties.class)
public class WebConfig implements WebMvcConfigurer {

    private final CorsProperties corsProperties;

    /** 쿼리와 경로 변수의 enum 변환 등록 */
    @Override
    public void addFormatters(FormatterRegistry registry) {

        registry
                .addConverterFactory(new CodeEnumConverterFactory());
    }

    /** 쿼리와 경로 변수에 enum 이름을 보내면 400, Spring Boot가 이 Bean을 기본 설정 대신 사용 */
    @Bean
    public ConfigurableWebBindingInitializer webBindingInitializer(
            @Qualifier("mvcConversionService") ConversionService conversionService,
            @Qualifier("mvcValidator") Validator validator
    ) {

        ConfigurableWebBindingInitializer initializer = new ConfigurableWebBindingInitializer();
        initializer
                .setConversionService(new StrictConversionService(conversionService));
        initializer
                .setValidator(validator);

        return initializer;
    }

    /** 설정에 적은 프론트엔드 주소만 허용 */
    @Override
    public void addCorsMappings(CorsRegistry registry) {

        registry
                .addMapping("/api/**")
                .allowedOrigins(corsProperties
                        .allowedOrigins()
                        .toArray(String[]::new))
                .allowedMethods("*")
                .allowCredentials(true);
    }
}
