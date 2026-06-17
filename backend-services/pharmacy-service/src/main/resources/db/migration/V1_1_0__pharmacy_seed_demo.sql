INSERT INTO dispense_order (
    id, dispense_no, status, prescription_id, prescription_no, medical_order_id, visit_case_id,
    registration_id, patient_id, doctor_staff_id, department_id, charge_bill_id, payment_record_id,
    paid_amount, paid_at, created_at, updated_at, version
) VALUES (
    1, 'DPDEMO000000000000000001', 'WAITING', 1, 'RXDEMO000000000000000001', 90011, 80001,
    70001, 1001, 301, 12, 810101, 820101, 28.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
);

INSERT INTO dispense_item (
    id, dispense_order_id, drug_id, drug_name, dosage, usage_method, frequency,
    duration_days, quantity, unit_price, amount, remarks, created_at, updated_at, version
) VALUES (
    1, 1, 6101, '阿莫西林胶囊', '0.5g', '口服', '每日三次',
    3, 2, 14.00, 28.00, '饭后服用', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
);
