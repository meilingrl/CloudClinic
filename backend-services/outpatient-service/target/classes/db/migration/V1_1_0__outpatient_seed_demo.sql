INSERT INTO visit_case (
    visit_no, registration_id, patient_id, department_id, department_name,
    doctor_profile_id, doctor_staff_id, doctor_name, appointment_date,
    charge_bill_id, status, created_at, updated_at, created_by, updated_by, version
) VALUES (
    'VISDEMO00000000000001', 9001, 1001, 10, '全科门诊',
    2001, 3001, '演示医生', CURRENT_DATE, 8001, 'WAITING',
    NOW(), NOW(), 'system', 'system', 0
);
