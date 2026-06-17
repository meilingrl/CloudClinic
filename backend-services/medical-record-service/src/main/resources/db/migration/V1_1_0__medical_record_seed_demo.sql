INSERT INTO medical_record_draft (
    id, draft_no, visit_case_id, patient_id, doctor_staff_id, department_id, ai_record_id,
    status, chief_complaint, present_illness, diagnosis, treatment_advice, rag_hit,
    ai_degraded, final_written_at, created_at, updated_at, version
) VALUES (
    1, 'MRD-DEMO-0001', 80001, 1001, 301, 12, 'ai-demo-record-1',
    'READY', '咳嗽三天', '患者咳嗽三天，偶有低热。', '上呼吸道感染',
    '遵医嘱用药，必要时复诊。', TRUE, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
);
