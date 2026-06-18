CREATE TABLE ops_query_audit (
    id BIGINT NOT NULL AUTO_INCREMENT,
    stream VARCHAR(32) NOT NULL,
    operator_id VARCHAR(64),
    operator_role VARCHAR(32),
    actor_type VARCHAR(32) NOT NULL,
    tenant VARCHAR(64),
    trace_id VARCHAR(64),
    target_count INT NOT NULL,
    degraded BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    version BIGINT,
    PRIMARY KEY (id),
    KEY idx_ops_query_audit_stream_created_at (stream, created_at),
    KEY idx_ops_query_audit_operator_id (operator_id)
);

CREATE TABLE ops_target_health_snapshot (
    id BIGINT NOT NULL AUTO_INCREMENT,
    query_audit_id BIGINT NOT NULL,
    service_name VARCHAR(64) NOT NULL,
    stream VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    message VARCHAR(255),
    tenant VARCHAR(64),
    trace_id VARCHAR(64),
    checked_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    version BIGINT,
    PRIMARY KEY (id),
    KEY idx_ops_target_health_snapshot_service_stream (service_name, stream),
    KEY idx_ops_target_health_snapshot_status (status),
    CONSTRAINT fk_ops_target_health_snapshot_query_audit
        FOREIGN KEY (query_audit_id) REFERENCES ops_query_audit (id)
);

CREATE TABLE ops_command_audit (
    id BIGINT NOT NULL AUTO_INCREMENT,
    stream VARCHAR(32) NOT NULL,
    event_id BIGINT NOT NULL,
    action VARCHAR(32) NOT NULL,
    service_name VARCHAR(64) NOT NULL,
    subscriber_service VARCHAR(64),
    handler_name VARCHAR(128),
    operator_id VARCHAR(64),
    operator_role VARCHAR(32),
    actor_type VARCHAR(32) NOT NULL,
    tenant VARCHAR(64),
    trace_id VARCHAR(64),
    idempotency_key VARCHAR(128),
    request_json TEXT,
    result_status VARCHAR(32) NOT NULL,
    result_message VARCHAR(255),
    response_json TEXT,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    version BIGINT,
    PRIMARY KEY (id),
    KEY idx_ops_command_audit_stream_event (stream, event_id),
    KEY idx_ops_command_audit_service_action (service_name, action),
    KEY idx_ops_command_audit_operator_id (operator_id)
);
