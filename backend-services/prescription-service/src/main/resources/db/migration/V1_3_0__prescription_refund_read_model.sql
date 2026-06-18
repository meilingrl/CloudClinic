ALTER TABLE prescription_payment_read_model
    ADD COLUMN refund_record_id BIGINT;

ALTER TABLE prescription_payment_read_model
    ADD COLUMN refund_status VARCHAR(32) NOT NULL DEFAULT 'NONE';

ALTER TABLE prescription_payment_read_model
    ADD COLUMN refunded_amount DECIMAL(12, 2);

ALTER TABLE prescription_payment_read_model
    ADD COLUMN refunded_at DATETIME;

ALTER TABLE prescription_payment_read_model
    ADD COLUMN refund_source_event_id VARCHAR(64);
