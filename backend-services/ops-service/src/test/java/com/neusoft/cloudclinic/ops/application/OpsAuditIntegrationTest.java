package com.neusoft.cloudclinic.ops.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.ops.OpsServiceApplication;
import com.neusoft.cloudclinic.ops.dto.OpsActorContext;
import com.neusoft.cloudclinic.ops.dto.OpsCommandRequest;
import com.neusoft.cloudclinic.ops.dto.OpsDownstreamStatus;
import com.neusoft.cloudclinic.ops.dto.OpsEventStream;
import com.neusoft.cloudclinic.common.repository.IdempotencyRecordRepository;
import com.neusoft.cloudclinic.ops.repository.OpsCommandAuditRepository;
import com.neusoft.cloudclinic.ops.repository.OpsQueryAuditRepository;
import com.neusoft.cloudclinic.ops.repository.OpsTargetHealthSnapshotRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = OpsServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:opsaudittest;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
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
class OpsAuditIntegrationTest {

    @Autowired
    private OpsAggregationService aggregationService;

    @Autowired
    private OpsQueryAuditRepository queryAuditRepository;

    @Autowired
    private OpsTargetHealthSnapshotRepository healthSnapshotRepository;

    @Autowired
    private OpsCommandAuditRepository commandAuditRepository;

    @Autowired
    private IdempotencyRecordRepository idempotencyRecordRepository;

    @Test
    void aggregatePersistsQueryAuditAndTargetHealthSnapshot() {
        OpsActorContext actor = new OpsActorContext("ACCOUNT", "9001", "ADMIN", "tenant-a");

        var response = aggregationService.aggregate(OpsEventStream.OUTBOX, "trace-query", actor);

        assertThat(response.degraded()).isTrue();
        assertThat(queryAuditRepository.findAll()).singleElement().satisfies(audit -> {
            assertThat(audit.getStream()).isEqualTo("outbox");
            assertThat(audit.getOperatorId()).isEqualTo("9001");
            assertThat(audit.getOperatorRole()).isEqualTo("ADMIN");
            assertThat(audit.getTargetCount()).isEqualTo(1);
            assertThat(audit.getDegraded()).isTrue();
        });
        assertThat(healthSnapshotRepository.findByServiceName("billing-service")).singleElement().satisfies(snapshot -> {
            assertThat(snapshot.getStream()).isEqualTo("outbox");
            assertThat(snapshot.getStatus()).isEqualTo(OpsDownstreamStatus.DISABLED.name());
            assertThat(snapshot.getTraceId()).isEqualTo("trace-query");
            assertThat(snapshot.getCheckedAt()).isNotNull();
        });
    }

    @Test
    void commandPersistsReplayOrSkipAuditWithHandlerContext() {
        OpsActorContext actor = new OpsActorContext("SERVICE", "api-gateway", "ops.event.skip", "tenant-b");
        OpsCommandRequest request = new OpsCommandRequest("billing-service", "manual skip after review",
                "ops-ui", "tenant-b", "medical-record-service", "archive-readiness",
                "BLOCKING_ACCEPTED", "accepted by ops");

        var response = aggregationService.skip(OpsEventStream.DEAD_LETTER, 88L, request, "trace-command",
                "idem-command", actor);
        var replay = aggregationService.skip(OpsEventStream.DEAD_LETTER, 88L, request, "trace-command",
                "idem-command", actor);

        assertThat(response.status()).isEqualTo(OpsDownstreamStatus.DEGRADED);
        assertThat(replay.status()).isEqualTo(OpsDownstreamStatus.DEGRADED);
        assertThat(commandAuditRepository.findByServiceNameAndAction("billing-service", "skip"))
                .singleElement()
                .satisfies(audit -> {
                    assertThat(audit.getStream()).isEqualTo("dead-letters");
                    assertThat(audit.getEventId()).isEqualTo(88L);
                    assertThat(audit.getSubscriberService()).isEqualTo("medical-record-service");
                    assertThat(audit.getHandlerName()).isEqualTo("archive-readiness");
                    assertThat(audit.getOperatorId()).isEqualTo("api-gateway");
                    assertThat(audit.getOperatorRole()).isEqualTo("ops.event.skip");
                    assertThat(audit.getIdempotencyKey()).isEqualTo("idem-command");
                    assertThat(audit.getResultMessage()).isEqualTo("target disabled");
                    assertThat(audit.getRequestJson()).contains("manual skip after review");
                    assertThat(audit.getResponseJson()).contains("DEGRADED");
                });
        assertThat(idempotencyRecordRepository.findByIdempotencyKey("idem-command"))
                .isPresent()
                .get()
                .extracting("action")
                .isEqualTo("OPS_EVENT_SKIP");
    }
}
