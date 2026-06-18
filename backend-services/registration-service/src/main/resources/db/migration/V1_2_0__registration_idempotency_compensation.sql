ALTER TABLE idempotency_record ADD COLUMN action VARCHAR(64);
ALTER TABLE idempotency_record ADD COLUMN business_key VARCHAR(128);
ALTER TABLE idempotency_record ADD COLUMN response_snapshot TEXT;
ALTER TABLE idempotency_record ADD COLUMN expires_at DATETIME;

UPDATE idempotency_record
SET action = business_type,
    business_key = business_type,
    response_snapshot = response_body,
    expires_at = CURRENT_TIMESTAMP;

ALTER TABLE idempotency_record ALTER COLUMN action SET NOT NULL;
ALTER TABLE idempotency_record ALTER COLUMN business_key SET NOT NULL;
ALTER TABLE idempotency_record ALTER COLUMN expires_at SET NOT NULL;
ALTER TABLE idempotency_record ALTER COLUMN business_type DROP NOT NULL;
ALTER TABLE idempotency_record ADD CONSTRAINT uk_idempotency_record_key UNIQUE (idempotency_key);

ALTER TABLE registration ADD COLUMN compensation_status VARCHAR(32);
ALTER TABLE registration ADD COLUMN compensation_action VARCHAR(64);
ALTER TABLE registration ADD COLUMN compensation_context TEXT;
ALTER TABLE registration ADD COLUMN compensation_retry_count INT DEFAULT 0;
ALTER TABLE registration ADD COLUMN next_compensation_retry_at DATETIME;
