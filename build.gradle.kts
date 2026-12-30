plugins {
    alias(libs.plugins.spring.boot) apply false
}

subprojects {
    apply(plugin = "java")
    apply(plugin = "jacoco")

    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion = JavaLanguageVersion.of(21)
        }
    }

    repositories {
        mavenCentral()
    }

    dependencies {
        val bom = platform(rootProject.libs.spring.boot.dependencies)
        "implementation"(bom)
        "compileOnly"(bom)
        "annotationProcessor"(bom)

        "compileOnly"("org.projectlombok:lombok")
        "annotationProcessor"("org.projectlombok:lombok")

        "testCompileOnly"("org.projectlombok:lombok")
        "testAnnotationProcessor"(bom)
        "testAnnotationProcessor"("org.projectlombok:lombok")

        "testImplementation"("org.springframework.boot:spring-boot-starter-test")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.compilerArgs.add("-parameters")
    }

    // 실제 외부 호출 테스트는 external 태그로 분리, 필요할 때만 externalTest로 실행
    tasks.named<Test>("test") {
        useJUnitPlatform {
            excludeTags("external")
        }
        finalizedBy("jacocoTestReport")
    }

    tasks.register<Test>("externalTest") {
        description = "Runs tests tagged external."
        group = "verification"
        testClassesDirs = project.the<SourceSetContainer>()["test"].output.classesDirs
        classpath = project.the<SourceSetContainer>()["test"].runtimeClasspath
        useJUnitPlatform {
            includeTags("external")
        }
    }
}
