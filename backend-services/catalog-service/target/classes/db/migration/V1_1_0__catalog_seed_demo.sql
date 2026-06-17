USE his_catalog;

INSERT INTO department (code, name, department_type, location, triage_enabled, triage_keywords, description, sort_order, status, created_at, updated_at, created_by, updated_by, version)
SELECT 'DEPT-IM', '内科', 'CLINICAL', '门诊二楼', 1, '发热,咳嗽,高血压', '演示内科', 10, 'ENABLED', NOW(6), NOW(6), 'system', 'system', 0
WHERE NOT EXISTS (SELECT 1 FROM department WHERE code = 'DEPT-IM');
INSERT INTO department (code, name, department_type, location, triage_enabled, triage_keywords, description, sort_order, status, created_at, updated_at, created_by, updated_by, version)
SELECT 'DEPT-SURG', '外科', 'CLINICAL', '门诊三楼', 1, '创伤,腹痛', '演示外科', 20, 'ENABLED', NOW(6), NOW(6), 'system', 'system', 0
WHERE NOT EXISTS (SELECT 1 FROM department WHERE code = 'DEPT-SURG');
INSERT INTO department (code, name, department_type, location, triage_enabled, triage_keywords, description, sort_order, status, created_at, updated_at, created_by, updated_by, version)
SELECT 'DEPT-LAB', '检验科', 'MEDICAL_TECH', '医技楼一楼', 0, NULL, '演示检验科', 30, 'ENABLED', NOW(6), NOW(6), 'system', 'system', 0
WHERE NOT EXISTS (SELECT 1 FROM department WHERE code = 'DEPT-LAB');

INSERT INTO staff_profile (staff_no, name, staff_role, department_id, department_name, title, phone, status, auth_account_id, account_binding_status, tenant, created_at, updated_at, created_by, updated_by, version)
SELECT 'DOC-001', '王医生', 'DOCTOR', d.id, d.name, '主任医师', '13800000001', 'ACTIVE', 200001, 'BOUND', 'default', NOW(6), NOW(6), 'system', 'system', 0
FROM department d WHERE d.code = 'DEPT-IM' AND NOT EXISTS (SELECT 1 FROM staff_profile WHERE staff_no = 'DOC-001');
INSERT INTO staff_profile (staff_no, name, staff_role, department_id, department_name, title, phone, status, auth_account_id, account_binding_status, tenant, created_at, updated_at, created_by, updated_by, version)
SELECT 'DOC-002', '李医生', 'DOCTOR', d.id, d.name, '副主任医师', '13800000002', 'ACTIVE', 200002, 'BOUND', 'default', NOW(6), NOW(6), 'system', 'system', 0
FROM department d WHERE d.code = 'DEPT-SURG' AND NOT EXISTS (SELECT 1 FROM staff_profile WHERE staff_no = 'DOC-002');

INSERT INTO doctor_profile (staff_id, specialty, introduction, registration_fee, consultation_capacity, can_register, created_at, updated_at, created_by, updated_by, version)
SELECT s.id, '呼吸与慢病', '擅长常见内科疾病诊疗', 25.00, 40, 1, NOW(6), NOW(6), 'system', 'system', 0
FROM staff_profile s WHERE s.staff_no = 'DOC-001' AND NOT EXISTS (SELECT 1 FROM doctor_profile WHERE staff_id = s.id);
INSERT INTO doctor_profile (staff_id, specialty, introduction, registration_fee, consultation_capacity, can_register, created_at, updated_at, created_by, updated_by, version)
SELECT s.id, '普外科', '擅长普外科门诊诊疗', 30.00, 35, 1, NOW(6), NOW(6), 'system', 'system', 0
FROM staff_profile s WHERE s.staff_no = 'DOC-002' AND NOT EXISTS (SELECT 1 FROM doctor_profile WHERE staff_id = s.id);

INSERT INTO doctor_schedule (doctor_profile_id, staff_id, doctor_name, department_id, department_name, schedule_date, time_slot, total_quota, remaining_quota, registration_fee, status, source, created_at, updated_at, created_by, updated_by, version)
SELECT dp.id, s.id, s.name, s.department_id, s.department_name, CURRENT_DATE + INTERVAL 1 DAY, 'MORNING', 30, 30, dp.registration_fee, 'OPEN', 'SEED', NOW(6), NOW(6), 'system', 'system', 0
FROM doctor_profile dp JOIN staff_profile s ON s.id = dp.staff_id
WHERE s.staff_no = 'DOC-001' AND NOT EXISTS (SELECT 1 FROM doctor_schedule WHERE doctor_profile_id = dp.id AND schedule_date = CURRENT_DATE + INTERVAL 1 DAY AND time_slot = 'MORNING');
INSERT INTO doctor_schedule (doctor_profile_id, staff_id, doctor_name, department_id, department_name, schedule_date, time_slot, total_quota, remaining_quota, registration_fee, status, source, created_at, updated_at, created_by, updated_by, version)
SELECT dp.id, s.id, s.name, s.department_id, s.department_name, CURRENT_DATE + INTERVAL 2 DAY, 'AFTERNOON', 25, 25, dp.registration_fee, 'OPEN', 'SEED', NOW(6), NOW(6), 'system', 'system', 0
FROM doctor_profile dp JOIN staff_profile s ON s.id = dp.staff_id
WHERE s.staff_no = 'DOC-002' AND NOT EXISTS (SELECT 1 FROM doctor_schedule WHERE doctor_profile_id = dp.id AND schedule_date = CURRENT_DATE + INTERVAL 2 DAY AND time_slot = 'AFTERNOON');
INSERT INTO doctor_schedule (doctor_profile_id, staff_id, doctor_name, department_id, department_name, schedule_date, time_slot, total_quota, remaining_quota, registration_fee, status, source, created_at, updated_at, created_by, updated_by, version)
SELECT dp.id, s.id, s.name, s.department_id, s.department_name, CURRENT_DATE + INTERVAL offsets.day_offset DAY,
       CASE WHEN MOD(offsets.day_offset, 2) = 0 THEN 'AFTERNOON' ELSE 'MORNING' END,
       30, 30, dp.registration_fee, 'OPEN', 'SEED', NOW(6), NOW(6), 'system', 'system', 0
FROM doctor_profile dp
JOIN staff_profile s ON s.id = dp.staff_id
JOIN (
    SELECT 1 AS day_offset UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
    UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7
) offsets
WHERE s.staff_no IN ('DOC-001', 'DOC-002')
  AND NOT EXISTS (
      SELECT 1 FROM doctor_schedule existing
      WHERE existing.doctor_profile_id = dp.id
        AND existing.department_id = s.department_id
        AND existing.schedule_date = CURRENT_DATE + INTERVAL offsets.day_offset DAY
        AND existing.time_slot = CASE WHEN MOD(offsets.day_offset, 2) = 0 THEN 'AFTERNOON' ELSE 'MORNING' END
  );

INSERT INTO medicine_catalog (medicine_code, generic_name, trade_name, specification, dosage_form, unit, price, stock_unit, status, created_at, updated_at, created_by, updated_by, version)
SELECT 'MED-001', '阿莫西林胶囊', '阿莫仙', '0.25g*24粒', '胶囊剂', '盒', 18.50, '盒', 'ENABLED', NOW(6), NOW(6), 'system', 'system', 0
WHERE NOT EXISTS (SELECT 1 FROM medicine_catalog WHERE medicine_code = 'MED-001');
INSERT INTO medicine_catalog (medicine_code, generic_name, trade_name, specification, dosage_form, unit, price, stock_unit, status, created_at, updated_at, created_by, updated_by, version)
SELECT 'MED-002', '布洛芬片', '芬必得', '0.2g*20片', '片剂', '盒', 12.00, '盒', 'ENABLED', NOW(6), NOW(6), 'system', 'system', 0
WHERE NOT EXISTS (SELECT 1 FROM medicine_catalog WHERE medicine_code = 'MED-002');
INSERT INTO medicine_catalog (medicine_code, generic_name, trade_name, specification, dosage_form, unit, price, stock_unit, status, created_at, updated_at, created_by, updated_by, version)
SELECT 'MED-003', '氯化钠注射液', '生理盐水', '250ml', '注射液', '瓶', 4.20, '瓶', 'ENABLED', NOW(6), NOW(6), 'system', 'system', 0
WHERE NOT EXISTS (SELECT 1 FROM medicine_catalog WHERE medicine_code = 'MED-003');

INSERT INTO medical_item (item_code, name, item_type, price, execution_department_id, execution_department_name, sample_requirement, body_part, treatment_instruction, status, created_at, updated_at, created_by, updated_by, version)
SELECT 'ITEM-EXAM-001', '胸部CT', 'EXAMINATION', 260.00, d.id, d.name, NULL, '胸部', NULL, 'ENABLED', NOW(6), NOW(6), 'system', 'system', 0
FROM department d WHERE d.code = 'DEPT-LAB' AND NOT EXISTS (SELECT 1 FROM medical_item WHERE item_code = 'ITEM-EXAM-001');
INSERT INTO medical_item (item_code, name, item_type, price, execution_department_id, execution_department_name, sample_requirement, body_part, treatment_instruction, status, created_at, updated_at, created_by, updated_by, version)
SELECT 'ITEM-LAB-001', '血常规', 'LAB_TEST', 35.00, d.id, d.name, '静脉血', NULL, NULL, 'ENABLED', NOW(6), NOW(6), 'system', 'system', 0
FROM department d WHERE d.code = 'DEPT-LAB' AND NOT EXISTS (SELECT 1 FROM medical_item WHERE item_code = 'ITEM-LAB-001');
INSERT INTO medical_item (item_code, name, item_type, price, execution_department_id, execution_department_name, sample_requirement, body_part, treatment_instruction, status, created_at, updated_at, created_by, updated_by, version)
SELECT 'ITEM-TREAT-001', '换药', 'TREATMENT', 20.00, d.id, d.name, NULL, '创面', '按医嘱换药', 'ENABLED', NOW(6), NOW(6), 'system', 'system', 0
FROM department d WHERE d.code = 'DEPT-SURG' AND NOT EXISTS (SELECT 1 FROM medical_item WHERE item_code = 'ITEM-TREAT-001');

INSERT INTO prescription_template (template_code, name, scope, department_id, doctor_profile_id, description, status, created_at, updated_at, created_by, updated_by, version)
SELECT 'TPL-PUBLIC-001', '普通感冒处方', 'PUBLIC', NULL, NULL, '演示公共处方模板', 'ENABLED', NOW(6), NOW(6), 'system', 'system', 0
WHERE NOT EXISTS (SELECT 1 FROM prescription_template WHERE template_code = 'TPL-PUBLIC-001');

INSERT INTO prescription_template_item (template_id, medicine_id, medicine_code, medicine_name, specification, dosage_form, unit_price, quantity, unit, dosage, frequency, usage_method, days, sort_order, created_at, updated_at, created_by, updated_by, version)
SELECT t.id, m.id, m.medicine_code, m.generic_name, m.specification, m.dosage_form, m.price, 1, m.unit, '1片', '每日三次', '口服', 3, 1, NOW(6), NOW(6), 'system', 'system', 0
FROM prescription_template t JOIN medicine_catalog m ON m.medicine_code = 'MED-002'
WHERE t.template_code = 'TPL-PUBLIC-001' AND NOT EXISTS (SELECT 1 FROM prescription_template_item WHERE template_id = t.id AND medicine_code = 'MED-002');
