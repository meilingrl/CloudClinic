package com.neusoft.cloudclinic.catalog.config;

import org.junit.jupiter.api.Test;
import org.springdoc.core.models.GroupedOpenApi;

import static org.assertj.core.api.Assertions.assertThat;

class Knife4jConfigTest {

    @Test
    void catalogOpenApiKeepsCatalogMetadataAndInternalGroupPaths() {
        Knife4jConfig config = new Knife4jConfig();

        assertThat(config.catalogOpenApi().getInfo().getTitle()).isEqualTo("CloudClinic Catalog Service");
        GroupedOpenApi group = config.catalogApiGroup();

        assertThat(group.getGroup()).isEqualTo("catalog");
        assertThat(group.getPathsToMatch())
                .contains("/api/catalog/**", "/api/doctor/**", "/api/internal/catalog/**");
    }
}
