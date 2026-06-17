INSERT INTO medical_tech_task (
    task_no, task_type, status, medical_order_id, visit_case_id, registration_id,
    patient_id, charge_bill_id, payment_record_id, item_id, item_name,
    created_at, updated_at, created_by, updated_by, version
) VALUES (
    'MTDEMO000000000000000001', 'EXAMINATION', 'CREATED', 90001, 80001, 70001,
    1001, 810001, 820001, 6001, '胸部CT',
    NOW(), NOW(), 'system', 'system', 0
);

INSERT INTO medical_tech_task (
    task_no, task_type, status, medical_order_id, visit_case_id, registration_id,
    patient_id, charge_bill_id, payment_record_id, item_id, item_name,
    created_at, updated_at, created_by, updated_by, version
) VALUES (
    'MTDEMO000000000000000002', 'LAB_TEST', 'CREATED', 90002, 80001, 70001,
    1001, 810002, 820002, 6002, '血常规',
    NOW(), NOW(), 'system', 'system', 0
);
