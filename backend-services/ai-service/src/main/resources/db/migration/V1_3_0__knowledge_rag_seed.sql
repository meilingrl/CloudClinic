INSERT INTO knowledge_document (document_no, title, scenario, source_type, source_key, version_label,
    knowledge_version, keyword_text, content, enabled, created_at, updated_at, version)
VALUES
('KDOCDEMO000000000000000000000001', '呼吸内科常见咳嗽分诊知识', 'TRIAGE', 'DEMO', 'demo:respiratory-cough',
    'v1', 1, '咳嗽,发热,呼吸内科,上呼吸道感染',
    '咳嗽伴低热超过三天时，建议优先呼吸内科评估。出现呼吸困难、胸痛或持续高热时需要提高紧急程度。',
    TRUE, NOW(), NOW(), 0),
('KDOCDEMO000000000000000000000002', '处方审核过敏史知识', 'PRESCRIPTION_REVIEW', 'DEMO',
    'demo:prescription-allergy', 'v1', 1, '过敏史,处方审核,用药风险',
    '处方审核必须核对患者过敏史、既往用药反应和药物相互作用。高风险提示需医生确认后才能进入处方确认。',
    TRUE, NOW(), NOW(), 0);

INSERT INTO knowledge_chunk (chunk_no, document_id, sequence_no, scenario, content, keyword_text, embedding_json,
    index_version, enabled, created_at, updated_at, version)
VALUES
('KCHKDEMO000000000000000000000001', 1, 1, 'TRIAGE',
    '咳嗽伴低热超过三天时，建议优先呼吸内科评估。',
    '咳嗽,发热,呼吸内科,上呼吸道感染', '[0.21,0.04,0.05]', 'mock-seed-v1', TRUE, NOW(), NOW(), 0),
('KCHKDEMO000000000000000000000002', 1, 2, 'TRIAGE',
    '出现呼吸困难、胸痛或持续高热时需要提高紧急程度。',
    '咳嗽,发热,呼吸内科,上呼吸道感染', '[0.32,0.04,0.05]', 'mock-seed-v1', TRUE, NOW(), NOW(), 0),
('KCHKDEMO000000000000000000000003', 2, 1, 'PRESCRIPTION_REVIEW',
    '处方审核必须核对患者过敏史、既往用药反应和药物相互作用。',
    '过敏史,处方审核,用药风险', '[0.41,0.04,0.04]', 'mock-seed-v1', TRUE, NOW(), NOW(), 0);

INSERT INTO vector_index_metadata (index_no, index_version, provider, status, chunk_count, active, enabled,
    description, created_at, updated_at, version)
VALUES
('VIDXDEMO000000000000000000000001', 'mock-seed-v1', 'MOCK', 'READY', 3, TRUE, TRUE,
    'Demo mock vector index. Redis VectorStore provider boundary is represented by provider/indexVersion metadata.',
    NOW(), NOW(), 0);
