package com.neusoft.cloudclinic.prescription.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import com.neusoft.cloudclinic.prescription.PrescriptionServiceApplication;
import com.neusoft.cloudclinic.prescription.domain.Prescription;
import com.neusoft.cloudclinic.prescription.domain.PrescriptionStatus;
import com.neusoft.cloudclinic.prescription.repository.PrescriptionRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootTest(classes = PrescriptionServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:prescription-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class PrescriptionServiceApplicationTest {

    @Autowired
    private PrescriptionOutboxEventPublisher outboxEventPublisher;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Test
    void contextLoadsWithPrescriptionAndCommonJpaRepositories() {
        EnableJpaRepositories repositories = PrescriptionServiceApplication.class
                .getAnnotation(EnableJpaRepositories.class);

        assertThat(outboxEventPublisher).isNotNull();
        assertThat(outboxEventRepository).isNotNull();
        assertThat(repositories.value())
                .contains("com.neusoft.cloudclinic.prescription.repository",
                        "com.neusoft.cloudclinic.common.repository");
    }

    @Test
    void flywaySchemaPersistsHighRiskManualOverrideAuditFields() {
        Prescription prescription = new Prescription();
        prescription.setPrescriptionNo("RXOVERRIDE001");
        prescription.setStatus(PrescriptionStatus.CONFIRMED);
        prescription.setVisitCaseId(80001L);
        prescription.setPatientId(1001L);
        prescription.setTotalAmount(new BigDecimal("28.00"));
        prescription.setConfirmedAiReviewId(201L);
        prescription.setManualOverrideReason("pharmacist approved high risk prescription");
        prescription.setApprovalReference("APPROVAL-20260618");

        Prescription saved = prescriptionRepository.saveAndFlush(prescription);
        Prescription reloaded = prescriptionRepository.findById(saved.getId()).orElseThrow();

        assertThat(reloaded.getManualOverrideReason()).isEqualTo("pharmacist approved high risk prescription");
        assertThat(reloaded.getApprovalReference()).isEqualTo("APPROVAL-20260618");
    }
}
