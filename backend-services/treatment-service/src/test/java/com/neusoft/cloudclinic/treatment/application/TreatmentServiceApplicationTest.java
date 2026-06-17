package com.neusoft.cloudclinic.treatment.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import com.neusoft.cloudclinic.treatment.TreatmentServiceApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootTest(classes = TreatmentServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:treatment-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class TreatmentServiceApplicationTest {

    @Autowired
    private TreatmentOutboxEventPublisher outboxEventPublisher;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Test
    void contextLoadsWithTreatmentAndCommonJpaRepositories() {
        EnableJpaRepositories repositories = TreatmentServiceApplication.class
                .getAnnotation(EnableJpaRepositories.class);

        assertThat(outboxEventPublisher).isNotNull();
        assertThat(outboxEventRepository).isNotNull();
        assertThat(repositories.value())
                .contains("com.neusoft.cloudclinic.treatment.repository",
                        "com.neusoft.cloudclinic.common.repository");
    }
}
