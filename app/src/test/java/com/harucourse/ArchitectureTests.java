package com.harucourse;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noCodeUnits;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import jakarta.persistence.Entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

/** 모든 모듈의 구조 규칙 검사, 새 모듈도 자동 포함 */
@DisplayName("모듈과 계층 규칙")
class ArchitectureTests {

    private static final String BASE = "com.harucourse";

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(BASE);

    private static final String[] ENTRY_PACKAGES = {
            "..controller..",
            "..scheduler..",
            "..listener..",
            "..api"
    };

    private static final String[] HELPER_PACKAGES = {
            "..helper..",
            "..handler..",
            "..policy..",
            "..repository..",
            "..store..",
            "..converter.."
    };

    private static final Set<String> CONVERTER_USERS = Set
            .of(
                    "..handler..",
                    "..repository..",
                    "..store.."
            );

    @Test
    @DisplayName("패키지와 이름 접미사 일치")
    void packageMatchesNameSuffix() {

        List<String[]> layers = List
                .of(
                        new String[] {"..controller..", "Controller"},
                        new String[] {"..scheduler..", "Scheduler"},
                        new String[] {"..listener..", "Listener"},
                        new String[] {"..facade..", "Facade"},
                        new String[] {"..service..", "Service"},
                        new String[] {"..policy..", "Policy"},
                        new String[] {"..repository..", "Repository"},
                        new String[] {"..store..", "Store"},
                        new String[] {"..handler..", "Handler"},
                        new String[] {"..helper..", "Helper"},
                        new String[] {"..converter..", "Converter"},
                        new String[] {"..constant..", "Constants"}
                );

        for (String[] layer : layers) {
            check(classes()
                    .that()
                    .resideInAPackage(layer[0])
                    .and()
                    .areTopLevelClasses()
                    .should()
                    .haveSimpleNameEndingWith(layer[1]));
        }
    }

    @Test
    @DisplayName("다른 모듈은 api 패키지로만 사용")
    void modulesUseOnlyPublicApi() {

        ArchCondition<JavaClass> useOnlyApi = new ArchCondition<>("use other modules only through api") {

            /** 다른 모듈의 api 밖 클래스 의존 검사 */
            @Override
            public void check(
                    JavaClass item,
                    ConditionEvents events
            ) {

                for (Dependency dependency : item
                        .getDirectDependenciesFromSelf()) {
                    JavaClass target = dependency
                            .getTargetClass();
                    String from = module(item);
                    String to = module(target);
                    boolean allowed = from
                            .isEmpty()
                            || to
                                    .isEmpty()
                            || to
                                    .equals(from)
                            || to
                                    .equals("common")
                            || !from
                                    .equals("common")
                                    && target
                                            .getPackageName()
                                            .startsWith(BASE + "." + to + ".api");

                    if (!allowed) {
                        events
                                .add(SimpleConditionEvent
                                        .violated(
                                                item,
                                                dependency
                                                        .getDescription()
                                        ));
                    }
                }
            }
        };

        check(classes()
                .should(useOnlyApi));
    }

    @Test
    @DisplayName("Api 클래스는 Facade에서만 호출")
    void onlyFacadesCallModuleApi() {

        check(noClasses()
                .that()
                .resideOutsideOfPackages(
                        "..facade..",
                        "..api"
                )
                .should()
                .dependOnClassesThat()
                .haveSimpleNameEndingWith("Api"));
    }

    @Test
    @DisplayName("진입부는 Facade, DTO, 공통, 프레임워크에만 의존")
    void entryPointsDependOnFacadeOnly() {

        for (String entry : ENTRY_PACKAGES) {
            check(classes()
                    .that()
                    .resideInAPackage(entry)
                    .should()
                    .onlyDependOnClassesThat()
                    .resideInAnyPackage(
                            entry,
                            "..facade..",
                            "..dto..",
                            "..type..",
                            BASE + ".common..",
                            "java..",
                            "jakarta..",
                            "org.springframework..",
                            "org.slf4j..",
                            "io.swagger.v3.oas.annotations..",
                            "lombok.."
                    ));
        }
    }

    @Test
    @DisplayName("위에서 아래로만 의존")
    void dependenciesPointDownward() {

        check(noClasses()
                .that()
                .resideInAPackage("..facade..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "..controller..",
                        "..scheduler..",
                        "..listener.."
                ));
        check(noClasses()
                .that()
                .resideInAPackage("..service..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "..controller..",
                        "..facade.."
                ));
        check(noClasses()
                .that()
                .resideInAPackage("..service..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..service.."));
        check(noClasses()
                .that()
                .resideInAnyPackage(HELPER_PACKAGES)
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "..controller..",
                        "..facade..",
                        "..service.."
                ));
    }

    @Test
    @DisplayName("Facade 간 의존 금지")
    void facadesDoNotDependOnFacades() {

        check(noClasses()
                .that()
                .resideInAPackage("..facade..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..facade.."));
    }

    @Test
    @DisplayName("Policy의 저장소, 외부 클라이언트 의존 금지")
    void policiesStayPure() {

        check(noClasses()
                .that()
                .resideInAPackage("..policy..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "..repository..",
                        "..store..",
                        "..handler..",
                        "java.sql..",
                        "jakarta.persistence..",
                        "org.springframework.jdbc..",
                        "org.springframework.data..",
                        "org.springframework.web.client.."
                ));
    }

    @Test
    @DisplayName("dto 패키지에는 record만, 최상위 record는 dto와 config 패키지에만 위치")
    void dtosAreRecords() {

        check(classes()
                .that()
                .resideInAPackage("..dto..")
                .should()
                .beRecords());
        check(classes()
                .that()
                .areTopLevelClasses()
                .and()
                .areRecords()
                .should()
                .resideInAnyPackage(
                        "..dto..",
                        "..config.."
                ));
    }

    @Test
    @DisplayName("@Autowired 금지, Spring bean 주입 필드는 private final")
    void usesConstructorInjection() {

        check(noFields()
                .should()
                .beAnnotatedWith(Autowired.class));
        check(noCodeUnits()
                .should()
                .beAnnotatedWith(Autowired.class));
        check(fields()
                .that()
                .areDeclaredInClassesThat()
                .areMetaAnnotatedWith(Component.class)
                .and()
                .areNotStatic()
                .should()
                .bePrivate()
                .andShould()
                .beFinal());
    }

    @Test
    @DisplayName("@Transactional은 Facade에만 선언")
    void transactionsStartInFacade() {

        check(noClasses()
                .that()
                .resideOutsideOfPackage("..facade..")
                .should()
                .beAnnotatedWith(Transactional.class));
        check(noMethods()
                .that()
                .areDeclaredInClassesThat()
                .resideOutsideOfPackage("..facade..")
                .should()
                .beAnnotatedWith(Transactional.class));
    }

    @Test
    @DisplayName("Entity는 entity 패키지에만 위치")
    void entitiesStayInside() {

        check(classes()
                .that()
                .areAnnotatedWith(Entity.class)
                .should()
                .resideInAPackage("..entity.."));
    }

    @Test
    @DisplayName("보조 객체 간 의존 금지(Handler, Repository, Store의 Converter 사용만 허용)")
    void helpersDoNotDependOnEachOther() {

        for (String helper : HELPER_PACKAGES) {
            boolean mayUseConverter = CONVERTER_USERS
                    .contains(helper);
            String[] forbidden = Stream
                    .of(HELPER_PACKAGES)
                    .filter(other -> !other
                            .equals(helper))
                    .filter(other -> !(mayUseConverter && other
                            .equals("..converter..")))
                    .toArray(String[]::new);

            check(noClasses()
                    .that()
                    .resideInAPackage(helper)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(forbidden));
        }
    }

    @Test
    @DisplayName("같은 패키지 안 보조 객체끼리도 의존 금지")
    void helpersInSamePackageDoNotDependOnEachOther() {

        ArchCondition<JavaClass> independent = new ArchCondition<>("not depend on another class in the same package") {

            /** 같은 패키지의 다른 최상위 클래스 의존 검사 */
            @Override
            public void check(
                    JavaClass item,
                    ConditionEvents events
            ) {

                for (Dependency dependency : item
                        .getDirectDependenciesFromSelf()) {
                    JavaClass target = dependency
                            .getTargetClass();
                    boolean samePackage = target
                            .getPackageName()
                            .equals(item
                                    .getPackageName());
                    boolean otherClass = !topLevel(target)
                            .equals(topLevel(item));

                    if (samePackage && otherClass) {
                        events
                                .add(SimpleConditionEvent
                                        .violated(
                                                item,
                                                dependency
                                                        .getDescription()
                                        ));
                    }
                }
            }
        };

        check(classes()
                .that()
                .resideInAnyPackage(HELPER_PACKAGES)
                .should(independent));
    }

    @Test
    @DisplayName("Helper는 판정하지 않으므로 예외 패키지 의존 금지")
    void helpersDoNotThrowDomainExceptions() {

        check(noClasses()
                .that()
                .resideInAPackage("..helper..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..exception.."));
    }

    @Test
    @DisplayName("enum은 type 패키지에만 위치")
    void enumsLiveInTypePackage() {

        check(classes()
                .that()
                .areEnums()
                .should()
                .resideInAPackage("..type.."));
        check(classes()
                .that()
                .resideInAPackage("..type..")
                .and()
                .areTopLevelClasses()
                .should()
                .beEnums());
    }

    @Test
    @DisplayName("예외는 exception 패키지에만 위치")
    void exceptionsLiveInExceptionPackage() {

        check(classes()
                .that()
                .areAssignableTo(Throwable.class)
                .should()
                .resideInAPackage("..exception.."));
        check(classes()
                .that()
                .resideInAPackage("..exception..")
                .and()
                .areTopLevelClasses()
                .should()
                .beAssignableTo(Throwable.class));
    }

    // 패키지에서 읽은 모듈 이름, 하루코스 밖이거나 시작 클래스면 빈 문자열
    private static String module(JavaClass type) {

        String name = type
                .getPackageName();

        if (!name
                .startsWith(BASE + ".")) {
            return "";
        }

        return name
                .substring(BASE
                        .length() + 1)
                .split("\\.")[0];
    }

    // 중첩 클래스를 감싼 최상위 클래스 이름
    private static String topLevel(JavaClass type) {

        String name = type
                .getName();
        int nested = name
                .indexOf('$');

        return nested < 0 ? name : name
                .substring(
                        0,
                        nested
                );
    }

    // 대상 클래스가 아직 없는 계층도 통과시키는 규칙 검사
    private static void check(ArchRule rule) {

        rule
                .allowEmptyShould(true)
                .check(CLASSES);
    }
}
