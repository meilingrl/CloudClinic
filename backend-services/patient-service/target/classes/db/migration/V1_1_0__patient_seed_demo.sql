INSERT INTO patient_profile (id, patient_no, real_name, gender, birth_date, phone, id_document_type, id_document_no,
    status, profile_status, auth_account_id, auth_username, account_binding_status, created_at, updated_at, version)
VALUES (1, 'P202606170001', '演示患者', 'UNKNOWN', '1990-01-01', '13800000000', 'ID_CARD', '110101199001010000',
    'ACTIVE', 'COMPLETE', 10001, 'patient_demo', 'BOUND', NOW(), NOW(), 0);

INSERT INTO pre_consultation_session (id, patient_id, session_no, status, chief_complaint, symptom_description,
    conversation_summary, prompt_version, ai_call_status, ai_record_id, rag_hit_summary, recommended_department_id,
    recommended_department_name, urgency, created_at, updated_at, version)
VALUES (1, 1, 'PCS202606170001', 'DEGRADED_COMPLETED', '咳嗽发热', '咳嗽两天伴低热',
    '咳嗽发热，建议全科门诊评估。', 'patient-preconsultation-mock-v1', 'DEGRADED', 'mock-ai-seed',
    'mock-rag-hit', 1, '全科门诊', 'MEDIUM', NOW(), NOW(), 0);

INSERT INTO pre_consultation_message (session_id, role, content, turn_no, prompt_version, ai_record_id, rag_hit_summary,
    created_at, updated_at, version)
VALUES (1, 'PATIENT', '咳嗽发热', 1, 'patient-preconsultation-mock-v1', NULL, NULL, NOW(), NOW(), 0),
       (1, 'AI', '请补充症状持续时间和是否发热。', 2, 'patient-preconsultation-mock-v1', 'mock-ai-seed',
        'mock-rag-hit', NOW(), NOW(), 0);

INSERT INTO triage_result (session_id, patient_id, department_id, department_name, doctor_snapshots_json,
    recommendation_reason, urgency, suggested_visit_type, summary, ai_record_id, ai_call_status, prompt_version,
    rag_hit_summary, degraded_reason, created_at, updated_at, version)
VALUES (1, 1, 1, '全科门诊', '[]', 'mock-triage', 'MEDIUM', '普通门诊', '咳嗽发热，建议全科门诊评估。',
    'mock-ai-seed', 'DEGRADED', 'patient-preconsultation-mock-v1', 'mock-rag-hit', 'mock-degraded', NOW(), NOW(), 0);
