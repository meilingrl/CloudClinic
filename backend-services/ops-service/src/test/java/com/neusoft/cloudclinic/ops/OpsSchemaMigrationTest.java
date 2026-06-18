package com.neusoft.cloudclinic.ops;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

class OpsSchemaMigrationTest {

    @Test
    void flywayCreatesOpsAuditTablesInHisOpsSchema() throws Exception {
        String url = "jdbc:h2:mem:opsmigration;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        Flyway.configure()
                .dataSource(url, "sa", "")
                .schemas("his_ops")
                .defaultSchema("his_ops")
                .createSchemas(true)
                .locations("classpath:db/migration")
                .load()
                .migrate();

        try (Connection connection = DriverManager.getConnection(url, "sa", "")) {
            DatabaseMetaData metaData = connection.getMetaData();
            List<String> tables = new ArrayList<>();
            try (var rs = metaData.getTables(null, "his_ops", "%", new String[] {"TABLE"})) {
                while (rs.next()) {
                    tables.add(rs.getString("TABLE_NAME").toLowerCase());
                }
            }

            assertThat(tables).contains("ops_query_audit", "ops_target_health_snapshot", "ops_command_audit");
        }
    }
}
