package com.neusoft.cloudclinic.patient.infrastructure.ai;

import com.neusoft.cloudclinic.patient.domain.AiCallStatus;
import com.neusoft.cloudclinic.patient.domain.TriageUrgency;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MockDegradedPreConsultationAiClientTest {

    private final MockDegradedPreConsultationAiClient client = new MockDegradedPreConsultationAiClient();

    @Test
    void askFollowUpReturnsStableAiRecordIdPrefix() {
        assertThat(followUp().aiRecordId()).startsWith("mock-ai-");
    }

    @Test
    void askFollowUpReturnsDegradedStatus() {
        assertThat(followUp().aiCallStatus()).isEqualTo(AiCallStatus.DEGRADED);
    }

    @Test
    void askFollowUpReturnsConversationSummary() {
        assertThat(followUp().conversationSummary()).isNotBlank();
    }

    @Test
    void triageReturnsStableAiRecordIdPrefix() {
        assertThat(triage("头痛").aiRecordId()).startsWith("mock-ai-");
    }

    @Test
    void triageReturnsDegradedStatus() {
        assertThat(triage("头痛").aiCallStatus()).isEqualTo(AiCallStatus.DEGRADED);
    }

    @Test
    void triageReturnsRecommendedDepartment() {
        assertThat(triage("头痛").departmentName()).isEqualTo("全科门诊");
    }

    @Test
    void triageReturnsRecommendedDoctorSnapshot() {
        assertThat(triage("头痛").recommendedDoctors())
                .singleElement()
                .extracting("doctorName")
                .isEqualTo("张医生");
    }

    @Test
    void triageReturnsDegradedReason() {
        assertThat(triage("头痛").degradedReason()).isNotBlank();
    }

    @Test
    void triageInfersEmergencyUrgency() {
        assertThat(triage("胸痛").urgency()).isEqualTo(TriageUrgency.EMERGENCY);
    }

    @Test
    void triageInfersHighUrgency() {
        assertThat(triage("高热").urgency()).isEqualTo(TriageUrgency.HIGH);
    }

    @Test
    void triageInfersMediumUrgency() {
        assertThat(triage("发热").urgency()).isEqualTo(TriageUrgency.MEDIUM);
    }

    @Test
    void triageInfersLowUrgency() {
        assertThat(triage("头痛").urgency()).isEqualTo(TriageUrgency.LOW);
    }

    private PreConsultationAiClient.AiFollowUpResponse followUp() {
        return client.askFollowUp(new PreConsultationAiClient.AiFollowUpRequest(1L, 100L, "v1", List.of()));
    }

    private PreConsultationAiClient.AiTriageResponse triage(String chiefComplaint) {
        return client.triage(new PreConsultationAiClient.AiTriageRequest(
                1L, 100L, chiefComplaint, null, null, null, List.of(), List.of(), List.of()));
    }
}
