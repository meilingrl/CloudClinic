CREATE TABLE idempotency_record (
    id BIGINT NOT NULL AUTO_INCREMENT,
    idempotency_key VARCHAR(128) NOT NULL,
    action VARCHAR(64) NOT NULL,
    business_key VARCHAR(128) NOT NULL,
    request_hash VARCHAR(64),
    response_snapshot TEXT,
    status VARCHAR(32) NOT NULL,
    expires_at DATETIME NOT NULL,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT uk_idempotency_record_key UNIQUE (idempotency_key)
);
