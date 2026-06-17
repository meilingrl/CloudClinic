package com.neusoft.cloudclinic.ai.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.ai.AiServiceApplication;
import com.neusoft.cloudclinic.ai.domain.AiScenario;
import com.neusoft.cloudclinic.ai.repository.PromptTemplateDefinitionRepository;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootTest(classes = AiServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:ai-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class AiServiceApplicationTest {

    @Autowired
    private PromptTemplateDefinitionRepository promptTemplateRepository;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Test
    void contextLoadsWithAiAndCommonJpaRepositories() {
        EnableJpaRepositories repositories = AiServiceApplication.class.getAnnotation(EnableJpaRepositories.class);

        assertThat(outboxEventRepository).isNotNull();
        assertThat(repositories.value())
                .contains("com.neusoft.cloudclinic.ai.repository", "com.neusoft.cloudclinic.common.repository");
        assertThat(promptTemplateRepository.findFirstByScenarioAndActiveTrueOrderByIdDesc(AiScenario.TRIAGE))
                .isPresent()
                .get()
                .extracting("templateVersion")
                .isEqualTo("triage-v1");
    }
}
