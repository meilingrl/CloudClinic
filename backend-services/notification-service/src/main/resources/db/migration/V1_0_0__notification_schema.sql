CREATE TABLE notification_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    deduplication_key VARCHAR(128) NOT NULL,
    source_event_id VARCHAR(64),
    source_command_id VARCHAR(64),
    source_service VARCHAR(64) NOT NULL,
    recipient_account_id BIGINT,
    recipient_role VARCHAR(64),
    recipient_department_id BIGINT,
    visit_case_id BIGINT,
    primary_topic VARCHAR(128) NOT NULL,
    title VARCHAR(128) NOT NULL,
    content VARCHAR(1024) NOT NULL,
    severity VARCHAR(32) NOT NULL,
    business_type VARCHAR(64),
    business_id VARCHAR(64),
    status VARCHAR(32) NOT NULL,
    read_at DATETIME,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT,
    CONSTRAINT uk_notification_deduplication UNIQUE (deduplication_key),
    INDEX idx_notification_recipient_cursor (recipient_account_id, id),
    INDEX idx_notification_status (recipient_account_id, status),
    INDEX idx_notification_dedup (deduplication_key)
);

CREATE TABLE notification_delivery (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    notification_id BIGINT NOT NULL,
    topic VARCHAR(128) NOT NULL,
    delivered_account_id BIGINT,
    status VARCHAR(32) NOT NULL,
    delivered_at DATETIME,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT,
    INDEX idx_notification_delivery_notification (notification_id),
    INDEX idx_notification_delivery_topic (topic)
);

CREATE TABLE notification_cursor (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    account_id BIGINT NOT NULL,
    last_seen_notification_id BIGINT NOT NULL,
    updated_seen_at DATETIME,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT,
    CONSTRAINT uk_notification_cursor_account UNIQUE (account_id)
);

CREATE TABLE outbox_event (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id VARCHAR(64) NOT NULL,
    event_type VARCHAR(128) NOT NULL,
    event_version INT NOT NULL,
    topic VARCHAR(256) NOT NULL,
    routing_key VARCHAR(256) NOT NULL,
    aggregate_type VARCHAR(64) NOT NULL,
    aggregate_id VARCHAR(64) NOT NULL,
    aggregate_version INT NOT NULL,
    payload_json TEXT NOT NULL,
    headers_json TEXT,
    status VARCHAR(32) NOT NULL,
    retry_count INT NOT NULL,
    next_retry_at DATETIME,
    published_at DATETIME,
    trace_id VARCHAR(64),
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT,
    CONSTRAINT uk_outbox_event_event_id UNIQUE (event_id),
    INDEX idx_outbox_event_status (status),
    INDEX idx_outbox_event_next_retry_at (status, next_retry_at)
);

CREATE TABLE outbox_delivery (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id VARCHAR(64) NOT NULL,
    consumer VARCHAR(128) NOT NULL,
    status VARCHAR(32) NOT NULL,
    retry_count INT,
    next_retry_at DATETIME,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT
);

CREATE TABLE inbox_event (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id VARCHAR(64) NOT NULL,
    event_type VARCHAR(128) NOT NULL,
    producer VARCHAR(128),
    payload TEXT,
    status VARCHAR(32) NOT NULL,
    received_at DATETIME,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT
);

CREATE TABLE idempotency_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    idempotency_key VARCHAR(128) NOT NULL,
    business_type VARCHAR(128) NOT NULL,
    request_hash VARCHAR(128),
    response_body TEXT,
    status VARCHAR(32) NOT NULL,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT
);

CREATE TABLE operation_audit (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    operator_id VARCHAR(64),
    operation_type VARCHAR(128),
    target_type VARCHAR(128),
    target_id VARCHAR(64),
    detail TEXT,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT
);
