CREATE TABLE registration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    registration_no VARCHAR(32) NOT NULL,
    patient_id BIGINT NOT NULL,
    pre_consultation_session_id BIGINT,
    schedule_id BIGINT,
    department_id BIGINT NOT NULL,
    department_name VARCHAR(128) NOT NULL,
    doctor_profile_id BIGINT NOT NULL,
    doctor_staff_id BIGINT,
    doctor_name VARCHAR(128) NOT NULL,
    doctor_title VARCHAR(128),
    appointment_date DATE NOT NULL,
    time_slot VARCHAR(64) NOT NULL,
    registration_fee DECIMAL(10,2) NOT NULL,
    status VARCHAR(32) NOT NULL,
    payment_status VARCHAR(32) NOT NULL,
    charge_bill_id BIGINT,
    queue_ticket_id BIGINT,
    cancel_reason VARCHAR(255),
    cancelled_at DATETIME,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT,
    CONSTRAINT uk_registration_no UNIQUE (registration_no),
    INDEX idx_registration_patient_status (patient_id, status),
    INDEX idx_registration_doctor_date (doctor_profile_id, appointment_date),
    INDEX idx_registration_charge_bill (charge_bill_id)
);

CREATE TABLE queue_ticket (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    registration_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    department_id BIGINT NOT NULL,
    doctor_profile_id BIGINT NOT NULL,
    appointment_date DATE NOT NULL,
    queue_no INT NOT NULL,
    status VARCHAR(32) NOT NULL,
    called_at DATETIME,
    accepted_at DATETIME,
    finished_at DATETIME,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT,
    CONSTRAINT uk_queue_ticket_registration UNIQUE (registration_id),
    INDEX idx_queue_doctor_date_status (doctor_profile_id, appointment_date, status),
    INDEX idx_queue_patient (patient_id)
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
