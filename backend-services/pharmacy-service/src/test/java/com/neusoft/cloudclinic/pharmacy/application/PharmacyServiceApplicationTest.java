package com.neusoft.cloudclinic.pharmacy.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import com.neusoft.cloudclinic.pharmacy.PharmacyServiceApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootTest(classes = PharmacyServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:pharmacy-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class PharmacyServiceApplicationTest {

    @Autowired
    private PharmacyOutboxEventPublisher outboxEventPublisher;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Test
    void contextLoadsWithPharmacyAndCommonJpaRepositories() {
        EnableJpaRepositories repositories = PharmacyServiceApplication.class
                .getAnnotation(EnableJpaRepositories.class);

        assertThat(outboxEventPublisher).isNotNull();
        assertThat(outboxEventRepository).isNotNull();
        assertThat(repositories.value())
                .contains("com.neusoft.cloudclinic.pharmacy.repository",
                        "com.neusoft.cloudclinic.common.repository");
    }
}
