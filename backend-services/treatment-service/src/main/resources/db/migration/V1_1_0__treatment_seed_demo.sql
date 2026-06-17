INSERT INTO treatment_execution_task (
    task_no, task_type, status, medical_order_id, visit_case_id, registration_id,
    patient_id, charge_bill_id, payment_record_id, item_id, item_name,
    created_at, updated_at, created_by, updated_by, version
) VALUES (
    'TRDEMO000000000000000001', 'TREATMENT', 'CREATED', 90011, 80001, 70001,
    1001, 810101, 820101, 6101, '雾化治疗',
    NOW(), NOW(), 'system', 'system', 0
);
