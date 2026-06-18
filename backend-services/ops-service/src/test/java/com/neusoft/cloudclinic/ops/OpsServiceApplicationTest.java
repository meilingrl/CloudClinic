package com.neusoft.cloudclinic.ops;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:opstest;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.flyway.enabled=false",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "cloudclinic.ops.targets[0].service-name=billing-service",
        "cloudclinic.ops.targets[0].base-url=http://127.0.0.1:9",
        "cloudclinic.ops.targets[0].enabled=false"
})
class OpsServiceApplicationTest {

    @Test
    void contextLoads() {
    }
}
