ALTER TABLE prescription ADD COLUMN withdraw_reason VARCHAR(512);
ALTER TABLE prescription ADD COLUMN compensation_status VARCHAR(32);
ALTER TABLE prescription ADD COLUMN compensation_action VARCHAR(64);
ALTER TABLE prescription ADD COLUMN compensation_context TEXT;
ALTER TABLE prescription ADD COLUMN compensation_retry_count INT DEFAULT 0;
ALTER TABLE prescription ADD COLUMN next_compensation_retry_at DATETIME;
