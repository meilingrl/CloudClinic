package com.neusoft.cloudclinic.billing.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.billing.BillingServiceApplication;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootTest(classes = BillingServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:billing-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.main.allow-bean-definition-overriding=true",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class BillingServiceApplicationTest {

    @Autowired
    private BillingOutboxEventPublisher outboxEventPublisher;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Test
    void contextLoadsWithBillingAndCommonJpaRepositories() {
        EnableJpaRepositories repositories = BillingServiceApplication.class
                .getAnnotation(EnableJpaRepositories.class);

        assertThat(outboxEventPublisher).isNotNull();
        assertThat(outboxEventRepository).isNotNull();
        assertThat(repositories.value())
                .contains("com.neusoft.cloudclinic.billing.repository",
                        "com.neusoft.cloudclinic.common.repository");
    }
}
