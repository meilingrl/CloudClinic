CREATE SCHEMA IF NOT EXISTS his_auth DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE his_auth;

CREATE TABLE user_account (
    id bigint NOT NULL AUTO_INCREMENT,
    account_id bigint NOT NULL,
    username varchar(64) NOT NULL,
    password_hash varchar(128) NOT NULL,
    account_status varchar(32) NOT NULL,
    default_role varchar(64),
    patient_id bigint,
    staff_id bigint,
    department_id bigint,
    profile_id bigint,
    tenant varchar(64),
    token_version bigint NOT NULL,
    permissions_version bigint NOT NULL,
    created_at datetime(6),
    updated_at datetime(6),
    created_by varchar(64),
    updated_by varchar(64),
    version bigint,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_account_account_id (account_id),
    UNIQUE KEY uk_user_account_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_account_role (
    user_account_id bigint NOT NULL,
    role_code varchar(64) NOT NULL,
    UNIQUE KEY uk_user_account_role (user_account_id, role_code),
    KEY idx_user_account_role_role_code (role_code),
    CONSTRAINT fk_user_account_role_account FOREIGN KEY (user_account_id) REFERENCES user_account (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE role_definition (
    id bigint NOT NULL AUTO_INCREMENT,
    role_code varchar(64) NOT NULL,
    role_name varchar(128) NOT NULL,
    description varchar(512),
    role_type varchar(32) NOT NULL,
    enabled bit NOT NULL,
    created_at datetime(6),
    updated_at datetime(6),
    created_by varchar(64),
    updated_by varchar(64),
    version bigint,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_definition_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE permission_definition (
    id bigint NOT NULL AUTO_INCREMENT,
    permission_code varchar(128) NOT NULL,
    permission_name varchar(128) NOT NULL,
    description varchar(512),
    permission_type varchar(32) NOT NULL,
    parent_code varchar(128),
    sort_order int,
    enabled bit NOT NULL,
    created_at datetime(6),
    updated_at datetime(6),
    created_by varchar(64),
    updated_by varchar(64),
    version bigint,
    PRIMARY KEY (id),
    UNIQUE KEY uk_permission_definition_permission_code (permission_code),
    KEY idx_permission_definition_parent_code (parent_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE role_permission_binding (
    id bigint NOT NULL AUTO_INCREMENT,
    role_code varchar(64) NOT NULL,
    permission_code varchar(128) NOT NULL,
    created_at datetime(6),
    updated_at datetime(6),
    created_by varchar(64),
    updated_by varchar(64),
    version bigint,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_permission_binding (role_code, permission_code),
    KEY idx_role_permission_binding_permission_code (permission_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE refresh_token (
    id bigint NOT NULL AUTO_INCREMENT,
    account_id bigint NOT NULL,
    token varchar(128) NOT NULL,
    expires_at datetime(6) NOT NULL,
    revoked bit NOT NULL,
    token_version bigint NOT NULL,
    created_at datetime(6),
    updated_at datetime(6),
    created_by varchar(64),
    updated_by varchar(64),
    version bigint,
    PRIMARY KEY (id),
    UNIQUE KEY uk_refresh_token_token (token),
    KEY idx_refresh_token_account_revoked (account_id, revoked)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE outbox_event (
    id bigint NOT NULL AUTO_INCREMENT,
    event_id varchar(64) NOT NULL,
    event_type varchar(128) NOT NULL,
    event_version int NOT NULL,
    topic varchar(256) NOT NULL,
    routing_key varchar(256) NOT NULL,
    aggregate_type varchar(64) NOT NULL,
    aggregate_id varchar(64) NOT NULL,
    aggregate_version int NOT NULL,
    payload_json text NOT NULL,
    headers_json text,
    status varchar(32) NOT NULL,
    retry_count int NOT NULL,
    next_retry_at datetime(6),
    published_at datetime(6),
    trace_id varchar(64),
    created_at datetime(6),
    updated_at datetime(6),
    created_by varchar(64),
    updated_by varchar(64),
    version bigint,
    PRIMARY KEY (id),
    UNIQUE KEY uk_outbox_event_event_id (event_id),
    KEY idx_outbox_event_status (status),
    KEY idx_outbox_event_next_retry_at (status, next_retry_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE outbox_delivery (
    id bigint NOT NULL AUTO_INCREMENT,
    event_id varchar(64) NOT NULL,
    subscriber_service varchar(64) NOT NULL,
    handler_name varchar(128) NOT NULL,
    delivery_status varchar(32) NOT NULL,
    attempt_count int NOT NULL,
    last_error text,
    last_attempt_at datetime(6),
    next_retry_at datetime(6),
    delivered_at datetime(6),
    manual_skip bit NOT NULL,
    skip_reason varchar(512),
    archive_impact varchar(32),
    skipped_by varchar(64),
    skipped_at datetime(6),
    created_at datetime(6),
    updated_at datetime(6),
    created_by varchar(64),
    updated_by varchar(64),
    version bigint,
    PRIMARY KEY (id),
    UNIQUE KEY uk_outbox_delivery_event_subscriber_handler (event_id, subscriber_service, handler_name),
    KEY idx_outbox_delivery_status (delivery_status),
    KEY idx_outbox_delivery_next_retry_at (delivery_status, next_retry_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE inbox_event (
    id bigint NOT NULL AUTO_INCREMENT,
    event_id varchar(64) NOT NULL,
    event_type varchar(128) NOT NULL,
    handler_name varchar(128) NOT NULL,
    source_service varchar(64) NOT NULL,
    aggregate_id varchar(64) NOT NULL,
    aggregate_version int NOT NULL,
    status varchar(32) NOT NULL,
    retry_count int NOT NULL,
    last_error text,
    processed_at datetime(6),
    trace_id varchar(64),
    manual_skip bit NOT NULL,
    skip_reason varchar(512),
    archive_impact varchar(32),
    skipped_by varchar(64),
    skipped_at datetime(6),
    created_at datetime(6),
    updated_at datetime(6),
    created_by varchar(64),
    updated_by varchar(64),
    version bigint,
    PRIMARY KEY (id),
    UNIQUE KEY uk_inbox_event_event_id (event_id),
    KEY idx_inbox_event_event_id (event_id),
    KEY idx_inbox_event_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE idempotency_record (
    id bigint NOT NULL AUTO_INCREMENT,
    idempotency_key varchar(128) NOT NULL,
    action varchar(64) NOT NULL,
    business_key varchar(128) NOT NULL,
    request_hash varchar(64),
    response_snapshot text,
    status varchar(32) NOT NULL,
    expires_at datetime(6) NOT NULL,
    created_at datetime(6),
    updated_at datetime(6),
    created_by varchar(64),
    updated_by varchar(64),
    version bigint,
    PRIMARY KEY (id),
    UNIQUE KEY uk_idempotency_record_key (idempotency_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE operation_audit (
    id bigint NOT NULL AUTO_INCREMENT,
    operation_type varchar(64) NOT NULL,
    business_type varchar(64) NOT NULL,
    business_id varchar(64) NOT NULL,
    operator_id varchar(64) NOT NULL,
    operator_role varchar(32),
    trace_id varchar(64),
    detail_json text,
    result varchar(32),
    created_at datetime(6),
    updated_at datetime(6),
    created_by varchar(64),
    updated_by varchar(64),
    version bigint,
    PRIMARY KEY (id),
    KEY idx_operation_audit_business (business_type, business_id),
    KEY idx_operation_audit_operator (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
