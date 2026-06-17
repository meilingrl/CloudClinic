INSERT INTO notification_record (
    deduplication_key, source_event_id, source_service, recipient_account_id, recipient_role,
    primary_topic, title, content, severity, business_type, business_id, status,
    created_at, updated_at, version
) VALUES (
    'seed:event:notification-demo-1', 'notification-demo-1', 'seed', 1, 'PATIENT',
    'user:1', '候诊状态更新', '您有一条候诊队列状态更新，请进入患者端查看。', 'INFO',
    'REGISTRATION', '1', 'UNREAD', NOW(), NOW(), 0
);

INSERT INTO notification_delivery (
    notification_id, topic, status, created_at, updated_at, version
) VALUES (
    LAST_INSERT_ID(), 'user:1', 'STORED', NOW(), NOW(), 0
);
