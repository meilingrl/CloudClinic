CREATE TABLE charge_bill (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    bill_no VARCHAR(32) NOT NULL,
    business_type VARCHAR(32) NOT NULL,
    business_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    paid_amount DECIMAL(12,2) NOT NULL,
    refunded_amount DECIMAL(12,2) NOT NULL,
    status VARCHAR(32) NOT NULL,
    paid_at DATETIME,
    source_service VARCHAR(64),
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT,
    CONSTRAINT uk_charge_bill_no UNIQUE (bill_no),
    CONSTRAINT uk_charge_bill_business UNIQUE (business_type, business_id),
    INDEX idx_charge_bill_patient_status (patient_id, status),
    INDEX idx_charge_bill_business_status (business_type, business_id, status)
);

CREATE TABLE charge_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    charge_bill_id BIGINT NOT NULL,
    item_name VARCHAR(128) NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    quantity DECIMAL(10,2) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    business_source VARCHAR(64) NOT NULL,
    refundable BIT NOT NULL,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT,
    INDEX idx_charge_item_bill (charge_bill_id)
);

CREATE TABLE payment_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    payment_no VARCHAR(40) NOT NULL,
    charge_bill_id BIGINT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    payment_method VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    paid_at DATETIME NOT NULL,
    operator_source VARCHAR(64),
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT,
    CONSTRAINT uk_payment_no UNIQUE (payment_no),
    INDEX idx_payment_charge_bill (charge_bill_id)
);

CREATE TABLE refund_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    charge_bill_id BIGINT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT
);

CREATE TABLE invoice_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    invoice_no VARCHAR(40) NOT NULL,
    charge_bill_id BIGINT NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT
);

CREATE TABLE settlement_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    settlement_date DATE NOT NULL,
    total_paid_amount DECIMAL(12,2) NOT NULL,
    total_refunded_amount DECIMAL(12,2) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT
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
