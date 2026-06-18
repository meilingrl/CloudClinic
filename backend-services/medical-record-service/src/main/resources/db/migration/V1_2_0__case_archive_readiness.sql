CREATE TABLE case_archive_readiness (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    visit_case_id BIGINT NOT NULL,
    payment_completed BOOLEAN,
    refund_in_progress BOOLEAN,
    medical_tech_result_completed BOOLEAN,
    treatment_completed BOOLEAN,
    dispense_completed BOOLEAN,
    source_snapshot TEXT,
    last_fact_at DATETIME,
    created_at DATETIME,
    updated_at DATETIME,
    created_by VARCHAR(64),
    updated_by VARCHAR(64),
    version BIGINT,
    CONSTRAINT uk_case_archive_readiness_visit UNIQUE (visit_case_id),
    INDEX idx_case_archive_readiness_visit (visit_case_id)
);
