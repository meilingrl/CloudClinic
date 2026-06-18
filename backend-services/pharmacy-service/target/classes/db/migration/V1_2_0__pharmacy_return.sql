ALTER TABLE dispense_order
    ADD COLUMN return_status VARCHAR(32) NOT NULL DEFAULT 'NONE';

CREATE TABLE pharmacy_return_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    return_no VARCHAR(40) NOT NULL,
    dispense_order_id BIGINT NOT NULL,
    prescription_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    charge_bill_id BIGINT,
    payment_record_id BIGINT,
    refund_record_id BIGINT,
    reason VARCHAR(512) NOT NULL,
    status VARCHAR(32) NOT NULL,
    requested_by_staff_id BIGINT,
    requested_at DATETIME,
    completed_by_staff_id BIGINT,
    completed_at DATETIME,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT,
    CONSTRAINT uk_pharmacy_return_no UNIQUE (return_no),
    INDEX idx_pharmacy_return_order_status (dispense_order_id, status)
);
