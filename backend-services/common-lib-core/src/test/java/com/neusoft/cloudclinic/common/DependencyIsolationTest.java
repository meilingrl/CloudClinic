package com.neusoft.cloudclinic.common;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DependencyIsolationTest {

    @Test
    @DisplayName("common-lib-core pom 不直接声明 MVC/Tomcat/JPA/Flyway/DB/Knife4j WebMVC 依赖")
    void pomDoesNotDeclareBannedDependencies() throws Exception {
        String pom = Files.readString(Path.of("pom.xml"));
        assertThat(pom)
                .doesNotContain("<artifactId>spring-boot-starter-web</artifactId>")
                .doesNotContain("<artifactId>spring-webmvc</artifactId>")
                .doesNotContain("<artifactId>spring-boot-starter-tomcat</artifactId>")
                .doesNotContain("<artifactId>spring-boot-starter-data-jpa</artifactId>")
                .doesNotContain("<artifactId>flyway-core</artifactId>")
                .doesNotContain("<artifactId>flyway-mysql</artifactId>")
                .doesNotContain("<artifactId>mysql-connector-j</artifactId>")
                .doesNotContain("<artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>");
    }
}
