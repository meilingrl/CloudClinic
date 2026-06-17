package com.neusoft.cloudclinic.catalog;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CatalogModuleDependencyIsolationTest {

    @Test
    void catalogServicePomUsesMvcJpaFlywayKnife4jAndDoesNotUseWebfluxGateway() throws IOException {
        String pom = Files.readString(Path.of("pom.xml"));

        assertThat(pom).contains("<artifactId>common-lib-core</artifactId>");
        assertThat(pom).contains("<artifactId>common-lib</artifactId>");
        assertThat(pom).contains("<artifactId>spring-boot-starter-web</artifactId>");
        assertThat(pom).contains("<artifactId>spring-boot-starter-data-jpa</artifactId>");
        assertThat(pom).contains("<artifactId>spring-boot-starter-security</artifactId>");
        assertThat(pom).contains("<artifactId>spring-boot-starter-validation</artifactId>");
        assertThat(pom).contains("<artifactId>spring-boot-starter-actuator</artifactId>");
        assertThat(pom).contains("<artifactId>flyway-core</artifactId>");
        assertThat(pom).contains("<artifactId>flyway-mysql</artifactId>");
        assertThat(pom).contains("<artifactId>mysql-connector-j</artifactId>");
        assertThat(pom).contains("<artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>");
        assertThat(pom).contains("<artifactId>spring-boot-maven-plugin</artifactId>");
        assertThat(pom).doesNotContain("spring-boot-starter-webflux");
        assertThat(pom).doesNotContain("spring-cloud-starter-gateway");
        assertThat(pom).doesNotContain("spring-cloud-gateway");
    }
}
