INSERT INTO registration (
    id, registration_no, patient_id, pre_consultation_session_id, schedule_id, department_id, department_name,
    doctor_profile_id, doctor_staff_id, doctor_name, doctor_title, appointment_date, time_slot, registration_fee,
    status, payment_status, charge_bill_id, queue_ticket_id, created_at, updated_at, version
) VALUES (
    1, 'REGDEMO000000000001', 1, 1, 1, 1, '全科门诊',
    1, 1, '王医生', '主任医师', CURRENT_DATE, '上午', 20.00,
    'WAITING', 'PAID', 1, 1, NOW(), NOW(), 0
);

INSERT INTO queue_ticket (
    id, registration_id, patient_id, department_id, doctor_profile_id, appointment_date, queue_no,
    status, created_at, updated_at, version
) VALUES (
    1, 1, 1, 1, 1, CURRENT_DATE, 1, 'WAITING', NOW(), NOW(), 0
);
