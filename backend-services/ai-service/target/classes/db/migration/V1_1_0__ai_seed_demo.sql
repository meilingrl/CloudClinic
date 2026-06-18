INSERT INTO prompt_template_definition (scenario, template_version, title, active, template_body, created_at, updated_at, version)
VALUES
('TRIAGE', 'triage-v1', '智能分诊 Prompt', TRUE, '根据患者主诉输出推荐科室、紧急程度和医生审核提示。', NOW(), NOW(), 0),
('PRE_CONSULTATION_CHAT', 'pre-consultation-chat-v1', '预问诊追问 Prompt', TRUE, '根据患者输入生成下一轮追问，不做最终诊断。', NOW(), NOW(), 0),
('DIAGNOSTIC_ASSIST', 'diagnostic-assist-v1', '诊断辅助 Prompt', TRUE, '根据初诊资料输出候选诊断，必须标记医生确认。', NOW(), NOW(), 0),
('ORDER_SUGGESTION', 'order-suggestion-v1', '医嘱建议 Prompt', TRUE, '输出检查、检验和处置建议，避免过度医疗。', NOW(), NOW(), 0),
('PRESCRIPTION_REVIEW', 'prescription-review-v1', '处方审核 Prompt', TRUE, '输出风险等级、相互作用和可确认状态。', NOW(), NOW(), 0),
('MEDICAL_RECORD_DRAFT', 'medical-record-draft-v1', '病历草稿 Prompt', TRUE, '将就诊资料整理为可编辑病历草稿。', NOW(), NOW(), 0),
('EXAMINATION_REPORT_ASSIST', 'examination-report-assist-v1', 'AI 初步检查报告 Prompt', TRUE, '根据检查执行摘要和影像资料生成初步检查报告，声明必须由检查医生复核。', NOW(), NOW(), 0),
('LAB_REPORT_ASSIST', 'lab-report-assist-v1', 'AI 初步检验报告 Prompt', TRUE, '根据检验项目、样本和指标生成初步检验解读，声明必须由检验医生复核。', NOW(), NOW(), 0),
('IMAGE_ANALYSIS', 'image-analysis-v1', '影像 AI 分析 Prompt', TRUE, '根据影像元数据输出结构化辅助分析、可视化提示和复核要求。', NOW(), NOW(), 0);
