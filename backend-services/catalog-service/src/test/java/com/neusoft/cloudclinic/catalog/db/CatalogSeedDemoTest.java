package com.neusoft.cloudclinic.catalog.db;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.FileCopyUtils;

import static org.assertj.core.api.Assertions.assertThat;

class CatalogSeedDemoTest {

    @Test
    void seedSqlContainsDemoCatalogFactsAndSevenDayOpenSchedules() throws IOException {
        String seedSql = resourceText("db/migration/V1_1_0__catalog_seed_demo.sql");

        assertThat(seedSql).contains("DEPT-IM", "DEPT-SURG", "DEPT-LAB");
        assertThat(seedSql).contains("DOC-001", "DOC-002");
        assertThat(seedSql).contains("MED-001", "MED-002", "MED-003");
        assertThat(seedSql).contains("ITEM-EXAM-001", "ITEM-LAB-001", "ITEM-TREAT-001");
        assertThat(seedSql).contains("TPL-PUBLIC-001");
        assertThat(seedSql).contains("SELECT 1 AS day_offset");
        assertThat(seedSql).contains("UNION ALL SELECT 7");
        assertThat(seedSql).contains("s.staff_no IN ('DOC-001', 'DOC-002')");
        assertThat(seedSql).contains("remaining_quota");
        assertThat(seedSql).contains("30, 30, dp.registration_fee, 'OPEN', 'SEED'");
        assertThat(seedSql).contains("NOT EXISTS");
    }

    private String resourceText(String path) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(
                new ClassPathResource(path).getInputStream(), StandardCharsets.UTF_8)) {
            return FileCopyUtils.copyToString(reader);
        }
    }
}
