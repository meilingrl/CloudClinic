package com.neusoft.cloudclinic.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.util.ClassUtils;

class ApiGatewayDependencyIsolationTest {

    private static final List<String> BANNED_ARTIFACT_IDS = List.of(
            "spring-boot-starter-web",
            "spring-webmvc",
            "spring-boot-starter-tomcat",
            "spring-boot-starter-data-jpa",
            "hibernate-core",
            "flyway-core",
            "mysql-connector-j",
            "knife4j-openapi3-jakarta-spring-boot-starter");

    private static final List<String> BANNED_ARTIFACT_PREFIXES = List.of("tomcat-embed-");

    private static final List<String> BANNED_CLASSES = List.of(
            "org.springframework.web.servlet.DispatcherServlet",
            "org.springframework.web.servlet.config.annotation.WebMvcConfigurer",
            "org.apache.catalina.startup.Tomcat",
            "jakarta.persistence.EntityManager",
            "org.hibernate.Session",
            "org.flywaydb.core.Flyway",
            "com.mysql.cj.jdbc.Driver",
            "com.github.xiaoymin.knife4j.spring.extension.OpenApiExtensionResolver");

    @Test
    @DisplayName("api-gateway pom 不直接声明 Servlet MVC Tomcat JPA Flyway DB 依赖")
    void pomDoesNotDeclareBannedDependencies() throws Exception {
        String pom = Files.readString(Path.of("pom.xml"));
        assertThat(hasDirectDependency(pom, "common-lib")).isFalse();
        assertThat(hasDirectDependency(pom, "spring-boot-starter-web")).isFalse();
        assertThat(hasDirectDependency(pom, "spring-webmvc")).isFalse();
        assertThat(hasDirectDependency(pom, "spring-boot-starter-tomcat")).isFalse();
        assertThat(hasDirectDependency(pom, "spring-boot-starter-data-jpa")).isFalse();
        assertThat(hasDirectDependency(pom, "hibernate-core")).isFalse();
        assertThat(hasDirectDependency(pom, "flyway-core")).isFalse();
        assertThat(hasDirectDependency(pom, "mysql-connector-j")).isFalse();
        assertThat(hasDirectDependency(pom, "knife4j-openapi3-jakarta-spring-boot-starter")).isFalse();
        assertThat(hasDirectDependency(pom, "swagger-ui")).isTrue();
        assertThat(pom).contains("<artifactId>common-lib-core</artifactId>");
    }

    @Test
    @DisplayName("api-gateway test/runtime classpath 不包含 Servlet MVC Tomcat JPA Flyway DB 依赖")
    void testRuntimeClasspathDoesNotContainBannedDependencies() {
        List<String> classpathArtifacts = effectiveClasspathArtifacts();
        assertThat(classpathArtifacts).anyMatch(artifact -> artifact.startsWith("spring-cloud-gateway-server-webflux-"));
        assertThat(classpathArtifacts).anyMatch(artifact -> artifact.startsWith("common-lib-core-")
                || artifact.equals("classes"));
        BANNED_ARTIFACT_IDS.forEach(artifactId -> assertThat(classpathArtifacts)
                .noneMatch(artifact -> artifact.startsWith(artifactId + "-")));
        BANNED_ARTIFACT_PREFIXES.forEach(prefix -> assertThat(classpathArtifacts)
                .noneMatch(artifact -> artifact.startsWith(prefix)));
        BANNED_CLASSES.forEach(className ->
                assertThat(ClassUtils.isPresent(className, getClass().getClassLoader()))
                        .as(className + " should be absent")
                        .isFalse());
    }

    private boolean hasDirectDependency(String pom, String artifactId) {
        return Pattern.compile("<dependency>\\s*(?:(?!<exclusions>).)*<artifactId>" + artifactId + "</artifactId>",
                        Pattern.DOTALL)
                .matcher(pom)
                .find();
    }

    private List<String> effectiveClasspathArtifacts() {
        return String.join(File.pathSeparator,
                System.getProperty("surefire.test.class.path", ""),
                System.getProperty("java.class.path", ""))
                .lines()
                .flatMap(line -> List.of(line.split(Pattern.quote(File.pathSeparator))).stream())
                .filter(entry -> !entry.isBlank())
                .map(entry -> Path.of(entry).getFileName().toString())
                .toList();
    }
}
