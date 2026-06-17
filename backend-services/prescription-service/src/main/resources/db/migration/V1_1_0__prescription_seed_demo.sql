INSERT INTO prescription (
    id, prescription_no, status, medical_order_id, visit_case_id, registration_id,
    patient_id, doctor_staff_id, department_id, diagnosis_summary, template_id,
    total_amount, created_at, updated_at, version
) VALUES (
    1, 'RXDEMO000000000000000001', 'DRAFT', 90011, 80001, 70001,
    1001, 301, 12, '上呼吸道感染', 501, 28.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
);

INSERT INTO prescription_item (
    id, prescription_id, drug_id, drug_name, dosage, usage_method, frequency,
    duration_days, quantity, unit_price, amount, remarks, created_at, updated_at, version
) VALUES (
    1, 1, 6101, '阿莫西林胶囊', '0.5g', '口服', '每日三次',
    3, 2, 14.00, 28.00, '饭后服用', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
);
