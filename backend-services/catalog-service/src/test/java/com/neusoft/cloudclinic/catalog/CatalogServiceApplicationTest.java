package com.neusoft.cloudclinic.catalog;

import com.neusoft.cloudclinic.catalog.config.AuthClientProperties;
import com.neusoft.cloudclinic.common.security.JwtProperties;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.util.FileCopyUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class CatalogServiceApplicationTest {

    @Test
    void applicationScansCatalogAndCommonJpaPackages() {
        EntityScan entityScan = CatalogServiceApplication.class.getAnnotation(EntityScan.class);
        EnableJpaRepositories repositories = CatalogServiceApplication.class.getAnnotation(EnableJpaRepositories.class);
        EnableConfigurationProperties properties =
                CatalogServiceApplication.class.getAnnotation(EnableConfigurationProperties.class);

        assertThat(entityScan).isNotNull();
        assertThat(entityScan.value())
                .contains("com.neusoft.cloudclinic.catalog.domain", "com.neusoft.cloudclinic.common.domain");
        assertThat(repositories).isNotNull();
        assertThat(repositories.value())
                .contains("com.neusoft.cloudclinic.catalog.repository", "com.neusoft.cloudclinic.common.repository");
        assertThat(properties).isNotNull();
        assertThat(properties.value()).contains(AuthClientProperties.class);
    }

    @Test
    void applicationYamlBindsSecurityAndAuthClientProperties() throws IOException {
        StandardEnvironment environment = loadApplicationYaml();
        JwtProperties jwtProperties = Binder.get(environment)
                .bind("cloudclinic.jwt", JwtProperties.class)
                .orElseThrow(() -> new AssertionError("cloudclinic.jwt should bind"));
        ServiceTokenProperties serviceTokenProperties = Binder.get(environment)
                .bind("cloudclinic.service-token", ServiceTokenProperties.class)
                .orElseThrow(() -> new AssertionError("cloudclinic.service-token should bind"));
        AuthClientProperties authClientProperties = Binder.get(environment)
                .bind("services.auth", AuthClientProperties.class)
                .orElseThrow(() -> new AssertionError("services.auth should bind"));

        assertThat(jwtProperties.getIssuer()).isEqualTo("cloudclinic");
        assertThat(serviceTokenProperties.getIssuer()).isEqualTo("cloudclinic-service");
        assertThat(authClientProperties.getBaseUrl()).isEqualTo("http://auth-service:8101");
        assertThatCode(() -> new JwtTokenProvider(jwtProperties)).doesNotThrowAnyException();
        assertThatCode(() -> new ServiceTokenProvider(serviceTokenProperties)).doesNotThrowAnyException();
    }

    @Test
    void applicationYamlAndFlywaySqlKeepCatalogSchemaInitializationContract() throws IOException {
        String applicationYaml = resourceText("application.yml");
        String schemaSql = resourceText("db/migration/V1_0_0__catalog_schema.sql");

        assertThat(applicationYaml).contains("createDatabaseIfNotExist=true");
        assertThat(applicationYaml).contains("create-schemas: true");
        assertThat(applicationYaml).contains("schemas: his_catalog");
        assertThat(applicationYaml).contains("default-schema: his_catalog");
        assertThat(schemaSql).contains("CREATE SCHEMA IF NOT EXISTS his_catalog");
        assertThat(schemaSql).contains("USE his_catalog");
        assertThat(schemaSql).contains("CREATE TABLE department");
        assertThat(schemaSql).contains("CREATE TABLE staff_profile");
        assertThat(schemaSql).contains("UNIQUE KEY uk_staff_profile_auth_account (auth_account_id)");
        assertThat(schemaSql).contains("CREATE TABLE doctor_schedule");
        assertThat(schemaSql).contains("CREATE TABLE outbox_event");
        assertThat(schemaSql).contains("CREATE TABLE outbox_delivery");
        assertThat(schemaSql).contains("CREATE TABLE inbox_event");
        assertThat(schemaSql).contains("CREATE TABLE idempotency_record");
        assertThat(schemaSql).contains("CREATE TABLE operation_audit");
    }

    private StandardEnvironment loadApplicationYaml() throws IOException {
        StandardEnvironment environment = new StandardEnvironment();
        List<PropertySource<?>> propertySources = new YamlPropertySourceLoader()
                .load("catalog-service", new ClassPathResource("application.yml"));
        for (PropertySource<?> propertySource : propertySources) {
            environment.getPropertySources().addFirst(propertySource);
        }
        return environment;
    }

    private String resourceText(String path) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(
                new ClassPathResource(path).getInputStream(), StandardCharsets.UTF_8)) {
            return FileCopyUtils.copyToString(reader);
        }
    }
}
